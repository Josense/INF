#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
export PATH="$PWD/../build/maestro-cli/maestro/bin:$PATH"
command -v maestro >/dev/null || { echo "请先安装 Maestro CLI" >&2; exit 1; }

serial=${1:-$(adb get-serialno)}
device=(adb -s "$serial" shell)
test_flow=(maestro --device "$serial" test)
app=com.josense.inf
user_id=$("${device[@]}" am get-current-user)
[[ $user_id =~ ^[0-9]+$ ]] || exit 1

mode() {
    local result
    result=$("${device[@]}" cmd appops get --user "$user_id" "$app" "$1")
    case "$result" in
        "$1: allow"*) echo allow ;;
        "$1: ignore"*|"$1: deny"*|"$1: default"*|"No operations"*) echo off ;;
        *) echo "无法确认 $1 的授权状态，停止测试。$result" >&2; return 1 ;;
    esac
}

set_mode() {
    "${device[@]}" cmd appops set --user "$user_id" "$app" "$1" "$2"
}

# 只临时收回原本已授予的权限，不给未授权的设备新增权限。
overlay=$(mode SYSTEM_ALERT_WINDOW)
usage=$(mode GET_USAGE_STATS)
restore() {
    local failed=0
    if [[ $overlay == allow ]]; then
        set_mode SYSTEM_ALERT_WINDOW allow || failed=1
    fi
    if [[ $usage == allow ]]; then
        set_mode GET_USAGE_STATS allow || failed=1
    fi
    if [[ $failed != 0 ]]; then
        echo "恢复权限失败，请检查 INF 的两项特殊权限。" >&2
        exit 1
    fi
}
trap restore EXIT
trap 'exit 130' INT TERM

blocked() {
    echo "测试 $1 / $2"
    "${test_flow[@]}" -e "OVERLAY_LABEL=$1" -e "USAGE_LABEL=$2" subflows/activity-detect-blocked.yaml
}

if [[ $overlay == allow ]]; then set_mode SYSTEM_ALERT_WINDOW ignore; fi
if [[ $usage == allow ]]; then set_mode GET_USAGE_STATS ignore; fi
blocked "去开启悬浮窗权限" "去开启使用情况访问权限"

if [[ $overlay == allow ]]; then
    set_mode SYSTEM_ALERT_WINDOW allow
    blocked "悬浮窗权限已开启" "去开启使用情况访问权限"
fi
if [[ $usage == allow ]]; then
    if [[ $overlay == allow ]]; then set_mode SYSTEM_ALERT_WINDOW ignore; fi
    set_mode GET_USAGE_STATS allow
    blocked "去开启悬浮窗权限" "使用情况访问权限已开启"
fi
restore
trap - EXIT
if [[ $overlay == allow && $usage == allow ]]; then
    "${test_flow[@]}" activity-detect.yaml
else
    echo "已跳过需要新增授权的组合。完整回归需预先授予两项权限。"
fi
