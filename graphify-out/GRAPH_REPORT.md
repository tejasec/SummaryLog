# Graph Report - .  (2026-10-23)

## Corpus Check
- Corpus is ~36,398 words - fits in a single context window. You may not need a graph.

## Summary
- 158 nodes · 202 edges · 17 communities detected
- Extraction: 72% EXTRACTED · 28% INFERRED · 0% AMBIGUOUS · INFERRED: 57 edges (avg confidence: 0.8)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- [[_COMMUNITY_Conversation Feed UI|Conversation Feed UI]]
- [[_COMMUNITY_Roborazzi Screenshot Testing|Roborazzi Screenshot Testing]]
- [[_COMMUNITY_Notification DAO Access|Notification DAO Access]]
- [[_COMMUNITY_AppDatabase Architecture|AppDatabase Architecture]]
- [[_COMMUNITY_Gemini AI & Main Screen|Gemini AI & Main Screen]]
- [[_COMMUNITY_Notification Collector Service|Notification Collector Service]]
- [[_COMMUNITY_Monitored Apps Management|Monitored Apps Management]]
- [[_COMMUNITY_Conversation Detail View|Conversation Detail View]]
- [[_COMMUNITY_Notification Repository|Notification Repository]]
- [[_COMMUNITY_Notification Image Helper|Notification Image Helper]]
- [[_COMMUNITY_App Whitelist Screen|App Whitelist Screen]]
- [[_COMMUNITY_Notification Prune Worker|Notification Prune Worker]]
- [[_COMMUNITY_Prototype Chat Engine|Prototype Chat Engine]]
- [[_COMMUNITY_PDF Export Utility|PDF Export Utility]]
- [[_COMMUNITY_Unit Tests|Unit Tests]]
- [[_COMMUNITY_Instrumented Tests|Instrumented Tests]]
- [[_COMMUNITY_Chat Message Model|Chat Message Model]]

## God Nodes (most connected - your core abstractions)
1. `Text` - 19 edges
2. `NotificationDao` - 19 edges
3. `SummaryLogMainScreen()` - 14 edges
4. `SummaryLogRootScreen()` - 12 edges
5. `UiScreenshotsTest` - 9 edges
6. `MonitoredAppDao` - 8 edges
7. `RichMarkdownContent()` - 7 edges
8. `NotificationCollectorService` - 6 edges
9. `SummaryLogTheme()` - 6 edges
10. `ConversationDetailScreen()` - 6 edges

## Surprising Connections (you probably didn't know these)
- `SummaryLogMainScreen()` --calls--> `isNotificationAccessGranted()`  [INFERRED]
  app/src/main/java/com/ts/summarylog/SummaryLogMainScreen.kt → app/src/main/java/com/ts/summarylog/MainActivity.kt
- `SummaryLogMainScreen()` --calls--> `isIgnoringBatteryOptimizations()`  [INFERRED]
  app/src/main/java/com/ts/summarylog/SummaryLogMainScreen.kt → app/src/main/java/com/ts/summarylog/MainActivity.kt
- `SummaryLogRootScreen()` --calls--> `ConversationDetailScreen()`  [INFERRED]
  app/src/main/java/com/ts/summarylog/MainActivity.kt → app/src/main/java/com/ts/summarylog/ui/conversations/ConversationDetailScreen.kt
- `SummaryLogRootScreen()` --calls--> `Text`  [INFERRED]
  app/src/main/java/com/ts/summarylog/MainActivity.kt → app/src/main/java/com/ts/summarylog/ui/RichMarkdownContent.kt
- `SummaryLogRootScreen()` --calls--> `SummaryLogMainScreen()`  [INFERRED]
  app/src/main/java/com/ts/summarylog/MainActivity.kt → app/src/main/java/com/ts/summarylog/SummaryLogMainScreen.kt

## Communities (24 total, 11 thin omitted)

### Community 0 - "Conversation Feed UI"
Cohesion: 0.13
Nodes (15): ConversationFeedScreen(), ConversationItemRow(), ConversationListScreen(), InsightsScreen(), StatMetricCard(), TopAppProgressRow(), BlinkingCursor(), ChatSectionHeader() (+7 more)

### Community 1 - "Roborazzi Screenshot Testing"
Cohesion: 0.16
Nodes (7): NotificationSearchBar(), MainActivity, SummaryLogApp(), SummaryLogRootScreen(), SummaryLogTheme(), CodeBlockView(), UiScreenshotsTest

### Community 3 - "AppDatabase Architecture"
Cohesion: 0.12
Nodes (7): AppDatabase, AppStat, ChatDao, ChatMessageEntity, ConversationSummary, MonitoredAppEntity, NotificationEntity

### Community 4 - "Gemini AI & Main Screen"
Cohesion: 0.19
Nodes (11): GeminiChatHelper, AppTab, isIgnoringBatteryOptimizations(), isNotificationAccessGranted(), openAppDetailsSettings(), openNotificationAccessSettings(), openOemAutoStartSettings(), requestIgnoreBatteryOptimizations() (+3 more)

### Community 7 - "Conversation Detail View"
Cohesion: 0.38
Nodes (5): ConversationDetailScreen(), MessageBubbleItem(), openSourceApp(), ConversationThreadsContainerScreen(), ConversationMetaEntity

### Community 10 - "App Whitelist Screen"
Cohesion: 0.83
Nodes (3): AppWhitelistScreen(), InstalledAppItem, loadInstalledApps()

## Knowledge Gaps
- **5 isolated node(s):** `AppTab`, `ChatMessage`, `MarkdownSegment`, `AppStat`, `ConversationSummary`
  These have ≤1 connection - possible missing edges or undocumented components.
- **11 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `SummaryLogMainScreen()` connect `Gemini AI & Main Screen` to `Conversation Feed UI`, `Roborazzi Screenshot Testing`, `AppDatabase Architecture`?**
  _High betweenness centrality (0.193) - this node is a cross-community bridge._
- **Why does `Text` connect `Conversation Feed UI` to `Roborazzi Screenshot Testing`, `App Whitelist Screen`, `Gemini AI & Main Screen`, `Conversation Detail View`?**
  _High betweenness centrality (0.182) - this node is a cross-community bridge._
- **Why does `NotificationDao` connect `Notification DAO Access` to `AppDatabase Architecture`?**
  _High betweenness centrality (0.165) - this node is a cross-community bridge._
- **Are the 17 inferred relationships involving `Text` (e.g. with `SummaryLogRootScreen()` and `SummaryLogMainScreen()`) actually correct?**
  _`Text` has 17 INFERRED edges - model-reasoned connections that need verification._
- **Are the 11 inferred relationships involving `SummaryLogMainScreen()` (e.g. with `SummaryLogRootScreen()` and `isNotificationAccessGranted()`) actually correct?**
  _`SummaryLogMainScreen()` has 11 INFERRED edges - model-reasoned connections that need verification._
- **Are the 9 inferred relationships involving `SummaryLogRootScreen()` (e.g. with `ConversationDetailScreen()` and `Text`) actually correct?**
  _`SummaryLogRootScreen()` has 9 INFERRED edges - model-reasoned connections that need verification._
- **What connects `AppTab`, `ChatMessage`, `MarkdownSegment` to the rest of the system?**
  _5 weakly-connected nodes found - possible documentation gaps or missing edges._