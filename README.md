# tokaAnchor

Nukkit 伺服器管理插件：封禁與關聯帳號、排程重啟、清理、維護模式、登入限制。管理員輸入 `/anchor admin` 開啟管理視窗；完整指令見 `/anchor help [頁]`。

[English](#english)

## 常用指令

| 指令 | 說明 | 權限 |
| --- | --- | --- |
| `/b <玩家> [時間] <原因>`、`/ub <玩家>` | 封禁與解除；時間如 `30m`、`12h`、`7d`、`2w`，省略為永久 | `tokaanchor.ban` |
| `/anchor list [頁]`、`/anchor link <玩家>` | 封禁名單、關聯帳號 | `tokaanchor.ban` |
| `/anchor restart <秒\|plan> [原因]` | 排定重啟，`status` 查看、`cancel` 取消 | `tokaanchor.admin` |
| `/anchor reload [<秒\|plan> [原因]\|cancel]` | 不帶參數只重讀本插件設定；帶時間則排定重新載入全部插件 | `tokaanchor.admin` |
| `/anchor clean [秒\|cancel]`（或 `/clean`） | 清理掉落物、經驗球、投射物與未命名生物 | `tokaanchor.admin` |
| `/anchor kill <玩家>` | 讓線上玩家死亡 | `tokaanchor.admin` |
| `/anchor maintenance <on\|off> [訊息]` | 維護模式 | `tokaanchor.admin` |
| `/anchor access <open\|linked>` | 切換登入限制 | `tokaanchor.admin` |

`/blist`、`/blink` 是 `/anchor list`、`/anchor link` 的簡短寫法。`/b`、`/ub` 等名稱被其他插件佔用時，改用 `/anchor ban`、`/anchor unban`。

## 權限

| 權限 | 內容 | 預設 |
| --- | --- | --- |
| `tokaanchor.use` | 查看說明 | 所有人 |
| `tokaanchor.ban` | 封禁、解封、封禁名單與關聯帳號 | op |
| `tokaanchor.admin` | 重啟、清理、維護、登入限制、代下指令與管理視窗 | op |
| `tokaanchor.keepmode` | 登入後還原離開前的遊戲模式 | op |
| `tokaanchor.enter` | 登入限制為 `linked` 時可進入伺服器 | 無 |

## 離線玩家的排隊指令

`/c <玩家> <指令>`（或 `/anchor run ...`）找不到線上的玩家時，如果 tokaProfiles 認得這個名稱，指令會先排隊，等該玩家下次登入時以其身分執行；不認得就維持「目標玩家不在線上」。tokaProfiles 不存在時不會排隊。

- 排隊的指令存在插件的資料庫（tokaStorage），重啟後還在。
- 玩家登入後等幾個 tick 再依排入的順序執行，每個指令一行記在後台；排入的管理員在線上時會收到通知。指令先從佇列移除再執行，當機時不會重複執行；玩家在執行完前離開時，未執行的指令放回佇列最前面。
- `/anchor run list [玩家]`：列出有等待指令的玩家，或某位玩家的指令與排了多久。
- `/anchor run cancel <玩家>`：取消該玩家等待中的所有指令。
- 以上都需要 `tokaanchor.admin`。指令補全只列出線上玩家，離線玩家的名稱需手動輸入。

`config.yml` 的 `run.queue`：

| 設定 | 預設 | 說明 |
| --- | --- | --- |
| `max-per-player` | 10 | 每位玩家同時最多排幾個，滿了拒絕 |
| `max-length` | 256 | 單一指令最大字元數，更長的拒絕 |
| `max-age-days` | 30 | 排隊超過幾天即捨棄（載入資料與玩家登入時檢查） |
| `join-delay-ticks` | 10 | 玩家登入後等幾個 tick 再執行 |

## 手動重啟與重新載入

`/anchor reload <秒|plan> [原因...]`：排定重新載入全部插件（`plan` 用預設時間：在線 1 人以下 5 秒，否則 60 秒），遊戲內與 Discord 聊天頻道都會即時通知並在 60、30、10 秒再提醒，時間到執行與主控台 `reload` 相同的重載；`/anchor reload cancel` 取消。不帶參數的 `/anchor reload` 仍是只重讀本插件設定。

`/anchor restart <秒|plan> [原因...]`：排定重啟（`plan` 同上），遊戲內倒數與頂端提示都會帶上原因，並在 Discord 紀錄頻道與聊天頻道送出一行「[重啟] 約 N 分鐘後重啟：原因」。取消（`/anchor restart cancel`）也會送出一行。

- 沒寫原因就用「例行更新」。原因最長 60 字，色碼、換行與所有 @ 會被去掉，所以不會標記任何人。
- 每日排程的重啟維持原本的倒數文字，不帶原因。
- `restart.countdown` 列出的倒數通知也會送到 Discord 聊天頻道。
- 原因只說大類，不透露內部細節（路徑、版本號、玩家資料、安全相關）。範例：「例行更新」、「套用更新」、「維護」、「修正問題」、「效能調整」。不要寫：「修補 xxx 漏洞」、「升級到 1.2.3」、「/home/... 檔案損毀」、「某某玩家的資料出錯」。
- Tab 補全可選「套用更新」「維護」「修正問題」，也可自行輸入。

補齊顯示 `permanent`，`perm` 仍可輸入。`commands.hide-aliases` 只整理顯示，不取消已註冊的簡寫。

## 依賴

### 必要

| 項目 | 用途 |
| --- | --- |
| Nukkit | 伺服器核心 |

### 選用

| 項目 | 用途 |
| --- | --- |
| tokaDiscordLink | 紀錄與重啟公告送到 Discord |
| tokaDisplay | 螢幕頂端的公告與倒數（沒有時用動作列） |
| tokaProfiles | 認出離線玩家，指令排到下次登入執行 |
| LuckPerms | 登入限制為 `linked` 時查詢 `tokaanchor.enter`（沒有時只有 op 與 `access.allow` 名單能進入） |

jar 內已包含，不需另外安裝：tokaStorage（GPL-3.0）、tokaI18n（GPL-3.0）、Gson（Apache-2.0）、SnakeYAML（Apache-2.0）、SQLite JDBC（Apache-2.0）、SLF4J（MIT）。

Java 版本見 `pom.xml`。建置：`build.ps1`。

## 授權

以 [GNU General Public License v3.0](LICENSE) 授權。

Copyright © zisunny104 與貢獻者。

---

# English

Server administration for Nukkit: bans and linked accounts, scheduled restarts, cleanup, maintenance mode and login restriction.

Set `language: en-US` in `config.yml` for English in-game text.

Admins type `/anchor admin` for the management window; `/anchor help [page]` lists everything.

| Command | Purpose | Permission |
|---|---|---|
| `/b <player> [time] <reason>`, `/ub <player>` | Ban and unban; time like `30m`, `12h`, `7d`, `2w`, omitted means permanent | `tokaanchor.ban` |
| `/anchor list [page]`, `/anchor link <player>` | Ban list, linked accounts | `tokaanchor.ban` |
| `/anchor restart <seconds\|plan> [reason]` | Schedule a restart; `status`, `cancel` | `tokaanchor.admin` |
| `/anchor reload <seconds\|plan> [reason]` | Schedule a reload of all plugins; without arguments rereads this plugin only | `tokaanchor.admin` |
| `/anchor clean [seconds\|cancel]` | Remove dropped items, orbs, projectiles and unnamed creatures | `tokaanchor.admin` |
| `/anchor kill <player>` | Kill an online player | `tokaanchor.admin` |
| `/anchor maintenance <on\|off> [message]` | Maintenance mode | `tokaanchor.admin` |
| `/anchor access <open\|linked>` | Login restriction | `tokaanchor.admin` |
| `/c <player> <command>` | Run a command as a player; queued for offline players when tokaProfiles knows them | `tokaanchor.admin` |

Other permissions: `tokaanchor.use` (help, everyone), `tokaanchor.keepmode` (game mode restored at login, OP), `tokaanchor.enter` (may log in while access is `linked`, nobody by default).

## Dependencies

**Required**

| Item | Used for |
|---|---|
| Nukkit | Server core |

**Optional**

| Item | Used for |
|---|---|
| tokaDiscordLink | Logs and restart notices on Discord |
| tokaDisplay | Top-of-screen countdown (action bar otherwise) |
| tokaProfiles | Queuing commands for offline players |
| LuckPerms | Checks `tokaanchor.enter` when login is restricted to `linked` (without it only operators and `access.allow` names get in) |

Bundled libraries are listed in the Chinese section above. Java version: see `pom.xml`. Build: `build.ps1`.

## License

[GNU General Public License v3.0](LICENSE). Copyright © zisunny104 and contributors.


## 指令入口

`/anchor` 顯示插件簡介與可用入口，`/anchor help` 查看完整指令說明。
`/anchor admin` 開啟管理視窗，需具備對應管理權限。
後台使用文字指令；視窗需在遊戲內開啟。
