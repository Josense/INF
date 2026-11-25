package com.josense.inf.topic.compose.state

import com.josense.inf.data.experiment.Experiment
import com.josense.inf.data.experiment.ExperimentTopic
import com.josense.inf.topic.compose.basiclayout.ComposeLogoIcon
import com.josense.inf.topic.compose.state.logindemo.MVILoginDemo


private val ComposeStateBasicSyntaxExperiment = Experiment(
    id = "compose_state_basic_syntax",
    name = "State & Remember",
    description = "Compose 状态管理",
    icon = ComposeLogoIcon,
    page = ::StaticBasicSyntaxDemo,
    topic = ExperimentTopic.Compose,
)

private val ComposeStateMviManageExperiment = Experiment(
    id = "compose_state_manage_by_mvi",
    name = "用 MVI 管理状态",
    description = "Compose 状态管理",
    icon = ComposeLogoIcon,
    page = ::MVIDemo,
    topic = ExperimentTopic.Compose,
)

/**
 * 石头科技 一面面试 设计题 - 登录页面架构设计需求
 *
 * 登录页面包含用户名输入框、密码输入框、用户协议勾选框和登录按钮。
 * 用户名与密码的输入合法性决定登录按钮是否可点击。
 *
 * 点击登录按钮后，先校验用户协议是否已勾选：
 * - 若已勾选，直接发起登录网络请求；
 * - 若未勾选，先弹出协议确认弹框，待用户点击同意后再发起登录网络请求。
 *
 * 登录接口返回 User 对象，需将 User 缓存至本地文件。
 * 在网络请求成功的情况下，本地缓存操作不应被取消（cancel）中断，需保证缓存逻辑可靠执行。
 * 下次打开 App 时，根据本地缓存的 User 判定当前为登录态或非登录态。
 *
 * 实现要求：使用协程处理异步逻辑，并充分考虑代码可测试性。
 */
private val ComposeMVILoginDemoExperiment = Experiment(
    id = "compose_mvi_login_demo",
    name = "用 MVI 实现一个登录 demo",
    description = "Compose 状态管理",
    icon = ComposeLogoIcon,
    page = ::MVILoginDemo,
    topic = ExperimentTopic.Compose,
)

val ComposeStateManageExperiments = listOf(
    ComposeStateBasicSyntaxExperiment,
    ComposeStateMviManageExperiment,
    ComposeMVILoginDemoExperiment,
)

