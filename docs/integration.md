# EOS SSO 集成说明

## 架构

- **eos-gateway**（端口 8088）：唯一连接 `eos_sso_publictoken`，校验 EOS token，签发短期 `ssoTicket`，按 `app` + `redirect` 跳转到第三方。
- **Davinci**（示例）：`POST /api/v3/login/sso-ticket` 验票并签发本系统 JWT。

## 配置

### 1. eos-gateway `src/main/resources/application.yml`

- `eos.datasource.*`：EOS SQL Server
- `integration.ticket-secret`：与 Davinci 一致
- `integration.apps.davinci.base-url`：Davinci 访问地址（如 `http://127.0.0.1:8080`）
- `integration.apps.davinci.allowed-redirects`：允许落地的路径白名单

### 2. Davinci `config/application.yml`

```yaml
eos:
  integration:
    enabled: true
    ticket-secret: change-me-eos-ticket-secret  # 与 gateway 相同
    app-code: davinci
```

## EOS 菜单 redirect url（iframe）

统一指向中枢，不同 Tab 改 `redirect` 即可：

```text
http://127.0.0.1:8088/sso/launch?token={EOS_TOKEN}&app=davinci&redirect=%2F%23%2Fprojects&embedded=1
http://127.0.0.1:8088/sso/launch?token={EOS_TOKEN}&app=davinci&redirect=%2Fshare.html%23share%2Fdashboard&embedded=1
```

## 用户要求（Davinci）

- Davinci 须预先存在与 EOS `Username` **完全一致**的 `user.username`，且 `active=true`。

## 新增第三方

1. 在 gateway `integration.apps` 增加应用项。
2. 第三方实现 `sso-ticket` 验票（共享 `ticket-secret`）。
3. EOS 菜单：`/sso/launch?token=...&app=<code>&redirect=...`
