# Saving — Android app plan

> Status: Draft for build · Date: 18 December 2026 · Platform: Android

## 1. The idea in one page

**Saving** is a private, offline savings tracker. A person sets a goal, adds money when they save, and sees how close they are. It is a simple log, not a bank app.

**Working assumption:** the app tracks money a person chooses to save. It does not track spending, connect to a bank, or give financial advice. If you want a budget or expense tracker instead, sections 3, 4 and 8 change, but the UI, data and delivery plans still apply.

**The promise:** know how much you saved, what it is for, and what to do next in less than ten seconds.

**The core loop:**

1. Create a goal. For example: “Trip to Japan”, target 3,000, deadline June 2027.
2. Add money to the goal. Choose an amount and date. Add a note if useful.
3. See the new total, progress bar, and amount still needed.
4. Get a small, optional weekly nudge to add money.

**Product principles:**

1. **One clear number.** The home screen starts with total saved and progress.
2. **Fast logging.** A person can add money from Home in two taps after the amount is typed.
3. **Private by default.** Data stays on the phone. The app has no account, ads, or internet permission in v1.
4. **Encouraging, not judging.** Use calm words. Say “A little behind”, not “You failed”.
5. **Works offline.** Every core action works with no connection.
6. **Correct money math.** Store money in whole minor units. Never use floating-point numbers.

**Platform:** native Android. One codebase for phones, foldables, and tablets. The UI follows Android design guidance and Material 3 Expressive in Jetpack Compose.

**Business model for v1:** free. No ads, no in-app purchases, no account. Decide on monetisation after real use shows which features people value.

## 2. Users, jobs, and success

### Who it is for

- People who save for one or a few goals, such as an emergency fund, a trip, a phone, school, or a home deposit.
- People who want a private log without linking a bank account.
- People who find full budgeting apps too heavy.

### Jobs to be done

- “When I put money aside, I want to record it quickly, so my total stays correct.”
- “When I open the app, I want to see how close I am, so I feel motivated.”
- “When I miss a week, I want a gentle reminder, not a guilt trip.”
- “When I make a mistake, I want to fix it without breaking my history.”

### What success looks like for the user

- They create a goal and add the first amount in the first session.
- They can explain their progress from the Home screen alone.
- They can fix a wrong entry in under 30 seconds.
- They trust that the numbers are correct and private.

### Product measures

Use these to judge v1. Do not collect them through third-party tracking in v1. Measure with opt-in research, test groups, or a privacy-safe method added later.

| Measure | Target direction |
| --- | --- |
| First-session activation | Most new users create a goal and add money |
| Time to log money | Under 10 seconds after the amount is known |
| Weekly return | Most active savers open the app at least once a week |
| Goal completion | Users complete at least one goal |
| Reminder opt-in | Enough users turn it on without it feeling forced |
| Quality | No crashes or data loss in core flows |
| Accessibility | Core flows pass TalkBack and large-text checks |

## 3. Scope

### v1.0 — release scope

| Area | Included |
| --- | --- |
| Welcome | One short welcome screen with currency choice. No account, no permission request. |
| Goals | Create, view, edit, and delete goals. Active and completed goals. Optional deadline, note, icon, colour accent, and starting amount. |
| Money entries | Add, withdraw, edit, and delete entries. Optional date and note. |
| Home | Total saved, total target, overall progress, net saved this month, and up to three active goals. |
| Goals list | Filter chips for Active and Completed. Nearest deadline first for active goals. |
| Goal detail | Saved amount, target, progress, remaining amount, due date, status, monthly guide, and full entry history. |
| Activity | All entries in date order. Filter by All, Added, Withdrawn. Tap to open the goal. |
| Insights | Net saved chart for 3, 6, or 12 months. Added, withdrawn, and net totals. Text view of chart data. |
| Settings | Currency (before first goal), theme, wallpaper colours, weekly reminder, app lock, delete all data, privacy note, app version. |
| Reminders | Optional weekly local reminder. No server. Asks for notification permission only when turned on. |
| Security | Optional app lock with phone biometric or screen lock. No custom PIN. |
| Backup | Android Auto Backup for the local database and settings. No account and no sync. |
| Layout | Phone, foldable, and tablet. Compact, medium, expanded, and wider windows. Light and dark themes. |
| Accessibility | Large text, TalkBack labels, 48dp touch targets, contrast-safe colour roles, reduced motion. |

### v1.1 — after release

- CSV export and import through the Android system file picker.
- Archive for completed or paused goals.
- Per-goal reminders and “due soon” reminders.
- Home-screen widget with total saved and one goal. This is the top v1.1 candidate.
- Search, sort, and pin goals.
- More icon and accent choices.
- Optional savings growth estimate. Make it opt-in and clearly separate it from real saved money.

### Later or never

- **Later:** multi-currency goals with conversion, shared goals, cloud sync, Wear OS tile, web or iOS app.
- **Not planned:** spending budget, bank account linking, automatic SMS or notification reading, investment advice, interest-rate promises, loans, ads, social feed.
- Bank linking and automatic transaction reading need heavy security, consent, and support work. They are not part of this product’s first version.

### Cut line if time runs short

Build in this order: goals and entries → Home and Goal detail → Activity → reminders and settings → Insights → app lock. If the date slips, ship the first four and move Insights and app lock to v1.1. Do not cut money correctness, backup, or accessibility.

## 4. Key user flows

### Flow A — First run

1. Open app. See one welcome screen: “Save for what matters.” Short line: “Private. Works offline. No account.”
2. Currency is preselected from the phone locale. Tap “Change” to pick another.
3. Tap “Start saving”.
4. Home shows an empty state: “Save for your next goal.” Button: “Create a goal”.
5. Create the first goal. Save. Goal detail opens.
6. Add the first amount or skip. If skipped, the goal still shows zero saved.

No permission prompts appear here. Ask for notification permission only when the reminder is turned on. Ask for biometric or screen lock only when app lock is turned on.

### Flow B — Add money from Home

1. Tap the “Add money” button.
2. If there is one active goal, choose it automatically. If there are more, pick a goal in a bottom sheet.
3. Enter the amount. Date defaults to today. Note is optional.
4. Tap “Add [amount]”.
5. The sheet closes. Home updates. A snackbar says “Added [amount] to [goal]” with “Undo”.

If all goals are completed, “Add money” still works and lets the person add extra to a goal. If there are no goals, Home hides the button and shows the empty state instead.

### Flow C — Withdraw money

1. Open a goal. Tap “Withdraw”.
2. Enter an amount from 1 up to the amount saved. Date defaults to today. Note is optional.
3. Tap “Withdraw [amount]”.
4. The total goes down. If a completed goal falls below its target, it becomes active again.
5. Show a snackbar with “Undo”.

Withdrawing more than the saved amount is blocked before saving. The message says: “You can withdraw up to [saved amount].”

### Flow D — Fix a mistake

- **Wrong note or amount on an entry:** open the entry from Goal detail. Edit it in the same sheet. Save. Totals update at once.
- **Wrong date:** edit the date in the sheet. Dates in the future are not allowed.
- **Delete an entry:** use the overflow menu on the entry. Confirm in a dialog. Totals update.
- **Delete a goal:** use the goal’s overflow menu. The dialog states that the goal and all its entries will be removed. Confirm.

### Flow E — Goal reached

1. A new add takes saved from below target to target or more.
2. The progress bar reaches 100%. The goal becomes completed.
3. Show a short completion bottom sheet once for that change. It says “Goal reached” with the goal name and saved amount. Haptic feedback is optional.
4. Primary action: “Done”. Secondary action: “Add extra” (optional).
5. No confetti storm. Use one soft motion moment. Skip most motion when system animations are off.

## 5. Information architecture and navigation

### Top-level destinations

Use four top-level destinations. Material guidance says a navigation bar needs three to five destinations of equal importance.

| Destination | Purpose | Icon style |
| --- | --- | --- |
| **Home** | Total saved, progress, and up to three active goals | Filled when selected, outlined otherwise |
| **Goals** | All active and completed goals | Same |
| **Activity** | All money entries in date order | Same |
| **Insights** | Monthly saving trend | Same |

Settings is not a tab. Open it from the gear icon in the Home top app bar.

### Full route map

```text
Welcome (only when setup is not complete)
└─ Home
   ├─ Settings
   │  ├─ Currency (only while no goal exists)
   │  ├─ Appearance
   │  ├─ Reminder
   │  └─ App lock
   ├─ Goals
   │  └─ Goal detail
   │     ├─ Add money (bottom sheet)
   │     ├─ Withdraw (bottom sheet)
   │     ├─ Edit entry (bottom sheet)
   │     └─ Edit goal
   ├─ New goal
   ├─ Activity
   │  └─ Goal detail
   └─ Insights
```

`New goal` and `Edit goal` open as full-screen destinations. Add, withdraw, and edit entry open as modal bottom sheets. Confirmations use dialogs.

### Navigation by window size

Use Android window size classes based on the app window, not the device type. A phone in split screen or a foldable in half-open posture can use a different class at any time.

| Window width | Navigation | Content |
| --- | --- | --- |
| **Compact** (under 600dp) | Flexible navigation bar, vertical items, bottom of window | One pane |
| **Medium** (600–839dp) | Flexible navigation bar, horizontal items, centred at bottom | One pane |
| **Expanded** (840–1199dp) | Navigation rail on the leading edge | Goals list and Goal detail side by side; Home can use two columns |
| **Large and extra-large** (1200dp and up) | Navigation rail | Same as expanded. Keep text and forms at a readable maximum width |

Implementation:

- Use the current stable Compose Material 3 flexible navigation bar (`ShortNavigationBar` where available) with a fallback to `NavigationBar` only if the stable library lacks it.
- Use Material 3 Adaptive navigation components to switch between bottom bar and rail as the window changes.
- Use **Navigation 3** with the Material 3 Adaptive `ListDetailSceneStrategy` for Goals. Do not build two separate tablet screens by hand.
- In expanded windows, Goals shows the list and detail panes. If no goal is selected, show a calm placeholder: “Choose a goal to see its details”.
- If a wide window shrinks to compact while a goal is open, keep the Goal detail visible. Back returns to the Goals list. This is the standard list-detail rule.
- On compact and medium, keep Home, Activity, and Insights as one pane. Cap form width at about 560dp and centre it.

### State and back behaviour

- Use a fixed start destination after setup: **Home**. Setup is a one-time conditional screen, not a start destination.
- Switching tabs keeps each tab’s scroll position and open filter.
- Tapping the active tab returns that tab to its root and scrolls to the top.
- Back follows the screen stack. Up and Back do the same thing inside the app.
- Add, withdraw, and edit sheets close on Back. Unsaved typed data in a sheet is discarded.
- `New goal` and `Edit goal` ask “Discard changes?” on Back when fields changed.
- Predictive back works through Navigation 3 and Material sheets. Do not hide system gesture areas.
- Preserve state through rotation and window resize with ViewModels and saved state.

## 6. UI design system

This section uses the official Android **Design & Plan** guidance and **Material 3 Expressive**. Material 3 Expressive is an update to Material 3, not a new design system. It adds flexible components, motion springs, emphasised type, richer shape, and stronger colour hierarchy. Use the current stable Compose Material 3 library and the Material Theme Builder at build time.

### 6.1 Colour

- Build the fallback palette with **Material Theme Builder** from one seed colour. Use a calm teal or green that suggests growth. Do not hand-pick random hex values for each role.
- Export light and dark `ColorScheme` values. Define every role the app uses: `primary`, `onPrimary`, `primaryContainer`, `onPrimaryContainer`, `secondary`, `tertiary`, `surface`, `surfaceContainer*`, `onSurface`, `onSurfaceVariant`, `outline`, `error`, and their `on*` pairs.
- On Android 12 and up, use **dynamic colour** from the wallpaper by default. Add a “Wallpaper colours” switch in Appearance. When it is off, or on older Android, use the seed palette.
- Use **primary** for the main action and selected state. Use **primary container** for the Home total card and active goal accents. Use **tertiary** for small celebratory accents and insight highlights. Use **error** only for destructive actions and validation.
- Use tonal surfaces to group content. Do not put a shadow or border on every card.
- Always pair status colour with text or an icon. Never use colour alone.
- Goal accents come from a small fixed set of accessible container/on-container pairs generated by Material Theme Builder. Do not offer a free colour picker in v1.
- Check every text/background pair: at least 4.5:1 for normal text and 3:1 for large text, icons, and progress tracks.

### 6.2 Typography

Use Roboto Flex through the Material 3 type scale. Use emphasised type styles from the current library where they exist; otherwise use the standard scale with stronger weight. Keep the set small and consistent.

| Role | Style | Use |
| --- | --- | --- |
| Hero amount | Display small or large emphasised | Total saved on Home; saved amount on Goal detail |
| Screen title | Headline small or title large | Top app bar titles and major section titles |
| Section title | Title large | “Your goals”, “History” |
| Card title | Title medium | Goal name, summary card titles |
| Main text | Body large | Notes, empty-state text, primary copy |
| Support text | Body medium | Dates, helper text, secondary details |
| Button text | Label large | Buttons and chips |
| Metadata | Label medium | Status badges, chart labels, small links. Never below 12sp |

- Use `sp` for all text. Respect the system font scale up to 200%. Do not turn off font scaling.
- Use tabular figures for money amounts when the font supports them, so digits line up in lists.
- Use a maximum of two or three type styles per card. The amount is the largest text on a goal card.
- Keep body text at 12sp or larger. Navigation labels are one or two short words and never shrink or wrap.

### 6.3 Shape and elevation

- Use the Material 3 shape scale from the theme. Cards use large rounded shapes. Bottom sheets use extra-large top corners. Dialogs use extra-large corners. Buttons, fields, and chips use pill shapes where the component default allows.
- Use **one signature shape** for the Home total card: a large expressive shape with one less-rounded corner. Do not repeat that shape everywhere.
- Use Material 3 Expressive shapes for goal icon holders and empty-state artwork. Keep progress bars rounded.
- Use tonal elevation first. Add small shadows only when a floating control must separate from scrolling content, such as the extended FAB.
- Keep cards mostly flat. Use spacing, type, and surface tone to build hierarchy before adding decoration.

### 6.4 Motion

- Use Material 3 Expressive motion springs for tab selection, sheet enter and exit, progress changes, and the goal-reached moment.
- Use short, quiet motion for routine changes. A list item moving after edit should settle, not bounce for a long time.
- Use exactly **two hero moments**:
  1. The Home total card filling its progress bar on first load or after a new entry.
  2. The goal-reached sheet with a soft progress fill, one shape change, and one gentle haptic.
- Use navigation transitions from Navigation 3. Do not invent custom transitions for every route.
- Respect the system animation scale and “Remove animations” setting. When motion is off, show the end state at once. Haptics follow system settings.

### 6.5 Layout, spacing, and icons

- Base spacing unit: 4dp. Use 4, 8, 12, 16, 24, 32, and 48dp. Do not sprinkle arbitrary values.
- Screen side padding: 16dp on compact, 24dp on medium and wider. Gap between cards: 12dp or 16dp. Card inner padding: 16dp or 20dp.
- Draw edge to edge. Apply system bar and display cutout insets. Keep buttons and FABs above the navigation bar and gesture inset.
- Touch targets are at least 48dp by 48dp, even when the icon looks smaller.
- Use Material Symbols icons, outlined by default. Use filled icons for selected navigation items and active filters. Use a curated goal icon set, for example: savings, flight, home, car, school, health, gift, device, celebration, other.
- Decorative icons have no accessibility label. Action icons have a clear label. Text does not repeat an icon’s label as a separate description.

### 6.6 Component map

| Need | Material component |
| --- | --- |
| Top-level navigation | Flexible navigation bar on compact and medium; navigation rail on expanded and wider |
| Screen actions | Top app bar with title; back icon on detail screens; overflow menu only for extra actions |
| Primary action on Home, Goals, Goal detail | Extended floating action button, right-aligned above the navigation bar or in the content area beside a rail |
| Goal progress | Linear progress indicator with rounded ends, plus a text percentage or amount |
| Money amount input | Outlined text field or amount field with a clear currency prefix, numeric keyboard, inline error text |
| Goal filters, activity filters, chart range | Filter chips. One choice per group is selected at a time |
| Add, withdraw, edit entry | Modal bottom sheet with a drag handle and clear title |
| Goal create and edit | Full-screen form with top app bar, Save, and Back |
| Dates | Material date picker in a dialog. Show the chosen date in the field |
| Destructive confirmation | Alert dialog with the action named clearly, for example “Delete goal” |
| Short result message | Snackbar with an optional Undo action |
| Empty states | Calm text, a simple icon or shape, and one clear action. No large illustrations that hide the action |
| Goal completion | Modal bottom sheet with one main action and one optional secondary action |
| Settings rows | Material list items with leading icon, clear title, optional helper text, trailing switch or chevron |

## 7. Screen specifications

All screens have five states to design: normal, empty, loading, error, and long content. Local data loads fast, so loading is a small placeholder or progress indicator, not a full-screen spinner. For database errors, show a short message and a Retry action; never show a blank screen.

### 7.1 Welcome

- One screen only. Title: “Save for what matters”. Support line: “Track your goals privately. Works offline. No account.”
- Field: “Currency” with the phone locale default and a “Change” button. Open a searchable list of currencies from the system list.
- Primary button: “Start saving”. No secondary “Skip” is needed because nothing is blocked; the default currency is already valid.
- No permissions are requested. No sign-in. No long walkthrough.
- After setup, never show this screen again unless the user clears app data.

### 7.2 Home

**Purpose:** answer “How much have I saved, and what should I look at now?”

```text
+--------------------------------------+
| Saving                         [gear] |  top app bar
+--------------------------------------+
|  +--------------------------------+  |
|  | Total saved                    |  |  signature shape card
|  | $2,480.00                      |  |  display, emphasised
|  | of $6,000.00 across 3 goals    |  |
|  | [##########------------] 41%   |  |  linear progress
|  | +$180.00 net this month        |  |
|  +--------------------------------+  |
|                                      |
|  Your goals                  See all  |
|  +--------------------------------+  |
|  | [icon] Trip to Japan           |  |
|  | $1,200.00 of $3,000.00    40%  |  |
|  | [#######---------------]       |  |
|  | $1,800.00 left - Jun 2027      |  |
|  +--------------------------------+  |
|  +--------------------------------+  |
|  | [icon] Emergency fund          |  |
|  | $1,280.00 of $3,000.00    43%  |  |
|  +--------------------------------+  |
|                                      |
|                         [ + Add money ] |  extended FAB
+--------------------------------------+
|  Home   Goals   Activity  Insights   |  flexible nav bar
+--------------------------------------+
```

Content and rules:

- Top app bar: title “Saving”, gear icon with content description “Settings”.
- Total card: sum saved for all existing goals, sum of all targets, progress bar capped at 100% with the real percentage written as text. Net this month uses entries dated in the current calendar month: adds minus withdrawals. Show a sign, such as “+$180.00” or “-$20.00”.
- If total saved is more than total target, keep the bar full and show “Goal reached” instead of a broken percentage over 100.
- “Your goals” shows up to three active goals. Sort by nearest target date first; goals with no date come after dated goals; then oldest first. Each card shows icon, name, saved, target, percentage, progress bar, remaining amount, and target date if set. If remaining is below one currency unit, show “Goal reached”.
- “See all” opens the Goals tab.
- Extended FAB: “Add money” when at least one goal exists. It opens the goal picker or the amount sheet. Hide it when there are no goals.
- Empty state (no goals): no total card. Show a simple icon, “Save for your next goal”, one short support line, and a primary “Create a goal” button.
- All goals completed: show the total card and a small completed summary in place of “Your goals”, with a link to the Completed filter. Keep the FAB for adding extra.
- Goal card tap opens Goal detail.

### 7.3 Goals

- Top app bar: “Goals”.
- Filter chips: “Active” and “Completed”. Default: Active. A count may appear in the label only if it stays short, for example “Active 3”.
- Active list: nearest target date first, then goals without dates by oldest first. Each row is a card with icon holder, name, saved/target, percentage, progress bar, and a short status line.
- Completed list: alphabetical by name. Show “Goal reached” with the saved amount and any extra amount.
- Extended FAB: “New goal”.
- Empty Active state: “No active goals yet. Create a goal to start.” Button: “New goal”. If completed goals exist, add a text button “See completed”.
- Empty Completed state: “Completed goals will appear here.”
- In expanded windows, this screen is the list pane. Selecting a card puts Goal detail in the detail pane.

### 7.4 Goal detail

**Purpose:** explain one goal and make adding or fixing money easy.

```text
+--------------------------------------+
| [back] Trip to Japan            [...] |  top app bar + overflow
+--------------------------------------+
|  +--------------------------------+  |
|  | [icon]  On track               |  |  status chip
|  | $1,200.00                      |  |  hero amount
|  | of $3,000.00                   |  |
|  | [##########------------] 40%   |  |
|  | $1,800.00 still needed        |  |
|  | Due 15 Jun 2027 - 18 months    |  |
|  | About $100.00 per month        |  |
|  | [ Withdraw ]                   |  |  tonal button
|  +--------------------------------+  |
|                                      |
|  History                             |
|  Today                               |
|  + $50.00  Weekly save      [menu]  |
|  + $120.00 Started goal     [menu]  |
|  12 Dec                             |
|  - $20.00  Small setback    [menu]  |
|                                      |
|                      [ + Add money ] |  extended FAB
+--------------------------------------+
```

Content and rules:

- Top app bar: Back, goal name, overflow menu with “Edit goal” and “Delete goal”. Long names use one line with ellipsis in the bar and wrap fully in the card.
- Hero card: status, saved, target, progress bar, real percentage as text, remaining, target date if set, monthly guide if it applies, and “Withdraw” tonal button. Completed goals show “Goal reached” and extra saved if any.
- Status chip uses text and icon, not colour alone. Status words: “On track”, “A little behind”, “Due soon”, “Past due”, “Goal reached”, “No deadline”. “Due soon” applies to an active goal due within 14 days and not marked past due.
- History groups entries by date, newest first. Each row shows signed amount (plus or minus and colour), note if present, and an overflow menu with “Edit entry” and “Delete entry”. The starting amount appears as a normal added entry with note “Starting amount”.
- Tapping an entry row opens Edit entry; the overflow menu is not the only way to reach edit. Every action has a visible button, not only a swipe.
- Extended FAB: “Add money”. On expanded windows, it sits at the bottom-end of the detail pane.
- No entries: “No money added yet. Add your first amount when you are ready.”
- Deleted goal: navigate back to the Goals list. If open in a detail pane, show the placeholder.

### 7.5 New goal and Edit goal

Use a full-screen form. Group related fields. Do not make one field per screen.

Fields, in order:

1. **Name** (required): 1–60 characters after trimming. Placeholder examples: “Trip to Japan”, “Emergency fund”.
2. **Target amount** (required): greater than zero, up to the app limit. Currency prefix from settings.
3. **Starting amount** (create only, optional): zero or more and not more than the target. Default zero. If above zero, create an added entry with today’s date and note “Starting amount”.
4. **Target date** (optional): today or later for a new selection. On edit, an existing overdue date stays visible until changed, and a new date must be today or later. Button “Clear date” is available.
5. **Icon** (optional): default chosen by the app. Curated grid with labels for accessibility.
6. **Colour accent** (optional): default chosen by the app. A small row of accessible swatches with a check mark and content description. Not required to save.
7. **Note** (optional): up to 200 characters, multi-line.

Actions:

- Top app bar: Close/Back, title “New goal” or “Edit goal”, text button “Save”.
- Bottom primary button “Create goal” or “Save changes” so it is reachable on tall phones. Both Save actions do the same thing.
- Save is disabled while required fields are empty or invalid, but show inline errors after a field is touched so the person knows why.
- On create, open Goal detail. If the starting amount equals the target, mark it complete and show the goal-reached sheet.
- On edit, lowercasing the target below saved makes the goal completed automatically. Changing the target date updates the monthly guide and status. Goal creation date does not change.
- Unsaved changes trigger “Discard changes?” on Back.

### 7.6 Add money, Withdraw, and Edit entry sheets

Use a modal bottom sheet. On wide windows, cap its width and centre it. The sheet scrolls when the keyboard is open.

Header by mode: “Add money”, “Withdraw money”, or “Edit entry”. For add and withdraw, show the goal name and its icon under the title so the person knows where the money goes.

Fields:

- **Amount** (required): positive. For withdraw, not more than the goal’s current saved amount. Use a numeric keyboard. Show the currency code or symbol in the field.
- **Date** (required): default today. A date in the future is not allowed. Use the Material date picker.
- **Note** (optional): up to 100 characters. Examples are hints, not stored data.
- **Type** (edit only): segmented button “Added” or “Withdrawn”. Changing type must still keep the goal’s saved amount at zero or more.

Actions:

- Primary button names the action and amount, for example “Add $50.00” or “Withdraw $20.00”. Disabled until valid.
- Secondary text button “Cancel”.
- After add, withdraw, or edit: close the sheet and show a short snackbar. For add and withdraw, include “Undo”, which restores the previous state in one database transaction.
- If a withdraw or edit would make the goal negative, block it and show an inline message. Never save a negative goal total.

### 7.7 Activity

- Top app bar: “Activity”.
- Filter chips: “All”, “Added”, “Withdrawn”. Default: All.
- Group by date with headers: “Today”, “Yesterday”, then formatted dates such as “12 Dec 2026”.
- Each row: goal icon holder, goal name, note or “Added”/“Withdrawn” if no note, signed amount, and time if useful. Positive amounts use a plus sign; withdrawals use a minus sign. Use text and sign as well as colour.
- Row tap opens Goal detail. Row overflow has “Edit entry” and “Delete entry” as a second route, or no menu at all on Activity to keep it simple. Keep edit and delete on Goal detail only if the row becomes crowded.
- Empty state: “No activity yet. Add money to a goal and it will show here.” Button: “Go to Goals”.
- Filtered empty state: “No withdrawals yet.” with a “Show all” action.

### 7.8 Insights

**Purpose:** show saving rhythm without promises about future returns.

- Top app bar: “Insights”.
- Range filter chips: “3 months”, “6 months”, “12 months”. Default: 6 months.
- Summary row: Net saved, Added, Withdrawn for the range. Net is adds minus withdrawals. Use the largest amount for Net saved.
- Bar chart by calendar month, oldest on the left and current month on the right. Positive net bars go up from zero and use primary. Negative net bars go down and use error. Label the current month as “This month” and mark it as partial. Do not show fake full-month numbers.
- Under the chart, a text list alternative: month, net, added, withdrawn. This is always present or available through a “View as list” toggle. Do not make the chart the only way to read the data.
- Empty state: no entries in the range. “No saving history for this period yet.”
- No forecasts, interest rates, investment returns, or advice.

### 7.9 Settings

Top app bar: Back and “Settings”. Group rows into clear sections with short headers.

**Money**
- Currency: value shown on the row. Enabled only while no goal exists. Helper text when locked: “Currency is fixed while goals exist, because amounts are not converted.” If all goals are deleted, it unlocks again.

**Appearance**
- Theme: System default, Light, or Dark. Default: System default.
- Wallpaper colours: switch. Shown only on Android 12 and up. Default: on.
- Short note: colours come from the phone wallpaper and always follow contrast rules.

**Reminders**
- “Weekly saving reminder” switch. Default: off.
- Day and time rows, enabled when the switch is on. Default: Sunday at 09:00 local time (or Monday if that is more natural for the locale).
- Helper: “A gentle nudge to add money. No amounts are shown in the notification.”
- Turning the switch on asks for notification permission in context. If permission is denied, keep the switch off and show “Open system settings”.

**Privacy and security**
- “Require unlock” switch. Default: off. Uses phone biometric or screen lock. Turning it on or off requires authentication.
- Helper: “Locks the app when you leave it. This does not encrypt the database. Android device encryption protects app files at rest.”
- When on, block screenshots and hide the app preview in the recent apps screen.
- “Delete all data” row in error colour. Requires confirmation and authentication if app lock is on. It deletes goals, entries, and settings, cancels reminders, and returns to Welcome. It shows that a cloud backup copy may remain under the person’s Google backup settings.

**About**
- Privacy note: data stays on the phone, no account, no ads, no internet permission. Backup note: Android Auto Backup may copy data to the person’s Google account.
- App version and open-source licences.
- Short disclaimer: “Saving is a manual tracking tool. It is not a bank or a financial adviser.”

### 7.10 Dialogs and transient states

- **Delete goal:** title “Delete [goal name]?” Body: “This deletes the goal and [N] entries. This cannot be undone.” Actions: Cancel, Delete goal.
- **Delete entry:** title “Delete this entry?” Body includes amount, goal, and date. Actions: Cancel, Delete.
- **Discard changes:** title “Discard changes?” Body: “Your edits will be lost.” Actions: Keep editing, Discard.
- **Snackbars:** short, one line when possible, one action at most. Place above the navigation bar and FAB. They time out in about 5–7 seconds when they offer Undo.
- **Validation:** errors appear under the field and are announced by TalkBack. Do not use a toast for errors.

## 8. Behaviour rules and calculations

These rules are the source of truth for code and tests. If a screen text and this table disagree, fix the screen.

### 8.1 Money

- Store every amount as a `Long` in **minor units**: cents for USD and EUR, yen for JPY, and so on. Use the currency’s real fraction digits from `java.util.Currency`. Do not assume two digits.
- Never use `Double` or `Float` for money. Parse input with `BigDecimal`. Use integer or `BigDecimal` math for totals and splits.
- Use one currency for the whole app in v1. It is chosen on Welcome. It is fixed while at least one goal exists. It unlocks if all goals are deleted. Changing it never converts old amounts.
- Cap one target or entry at 1,000,000,000 major units. Reject larger values with “Amount is too large”.
- Format money with the user’s locale and the chosen currency, for example `$1,200.00`, `1 200,00 €`, or `¥1,200`. Never show a bare number without a currency sign or code near the field.
- Amounts are positive in forms. Store entries as signed minor units: a positive number for money added, a negative number for money withdrawn. Zero is not allowed.

### 8.2 Goal totals and states

- **Saved amount** for a goal = sum of its entry amounts. Never store this sum as a separate field. This avoids drift when entries are edited or deleted.
- **Remaining amount** = max(0, target − saved).
- **Extra saved** = max(0, saved − target).
- **Total saved** on Home = sum of saved amounts for all existing goals. **Total target** = sum of all targets. Archived goals do not exist in v1.
- **Progress percent** = floor(saved × 100 ÷ target), capped at 100 for display. Keep the real percentage in the data for tests and accessibility. If saved is at or above target, show “Goal reached”, not “101%”.
- A goal is **Completed** when saved ≥ target. A goal is **Active** when saved < target. This state is derived from entries; it is not stored.
- Withdrawing below target changes a completed goal back to active at once. Adding extra above target keeps it completed and shows the extra amount.
- Lowering the target below saved makes a goal completed at once. Raising it above saved makes it active again.
- Deleting a goal deletes all its entries through a database cascade. There is no undo for goal deletion. The confirm dialog names the number of entries.

### 8.3 Dates

- An entry’s date is a **local calendar day**, stored as an epoch day (days since 1 Jan 1970). It is not a UTC timestamp. Do not let timezone changes move an entry to another day.
- A goal stores `created_on_epoch_day` (local day it was created) and `created_at` (UTC milliseconds for ordering). On-track math uses the local day.
- Entry date must be today or earlier. Goal target date must be today or later for any new or changed value. An existing overdue date may stay until the user changes it.
- A reminder uses the phone’s local timezone at the moment it is scheduled. Reschedule it when the timezone or system time changes.
- “Today” and “Yesterday” headings use the phone’s current local date at display time.

### 8.4 Status and monthly guide

Apply these rules in order:

| Order | Condition | Status | What to show |
| --- | --- | --- | --- |
| 1 | saved ≥ target | **Goal reached** | Extra saved if more than zero |
| 2 | target date is before today | **Past due** | Days overdue; “Set a new date or add money”. No monthly guide |
| 3 | active and target date is today or up to 14 days away | **Due soon** | “Due today” or “Due in N days”; remaining amount |
| 4 | no target date | **No deadline** | Remaining amount. No on-track status or monthly guide |
| 5 | saved ≥ expected saved | **On track** | Monthly guide if it applies |
| 6 | otherwise | **A little behind** | Monthly guide if it applies |

**Expected saved** for rule 5: take the goal’s `created_on_epoch_day` and target date. Let elapsed days be today minus creation day, clamped between 0 and total days. Let total days be target date minus creation day. Expected saved = target × elapsed days ÷ total days. Compare with saved plus a small tolerance of 1% of target (rounded down, at least one minor unit) so a one-cent rounding gap does not mark a goal as behind. If the goal was created today, it is on track.

**Monthly guide:** only for active goals with more than 31 days until the target date. Let `monthsLeft = ceil(daysLeft / 30.4375)`. Monthly amount = remaining ÷ monthsLeft, rounded up to the next minor unit. Copy: “About [amount] per month”. If 31 days or fewer remain, do not show a monthly amount; show the remaining amount and the due-soon line instead.

### 8.5 Home and Insights

- **Net this month** on Home = sum of signed entry amounts whose entry date is in the current calendar month, adds minus withdrawals. Use all existing goals.
- **Insights range:** the selected number of calendar months, ending with the current month. “3 months” in December shows October, November, and December. Entry date decides the month.
- **Monthly net** = sum of signed entries in that month. **Added** = sum of positive entries. **Withdrawn** = absolute sum of negative entries.
- The current month is partial. Label it “This month” and do not scale it up to look like a full month.
- If all three values are zero across the range, show the range empty state. A month with zero net still shows a zero marker or gap and is listed in the text view.

### 8.6 Transactions, undo, and edge cases

Every write that can affect a goal balance runs in one Room transaction:

- **Add money:** insert a positive entry. Any amount above zero is valid. It may take the goal above target.
- **Withdraw money:** read saved inside the transaction. Allow only if amount > 0 and amount ≤ saved. Insert a negative entry.
- **Edit entry:** read the goal’s saved total without this entry. If the new type is withdraw, require amount ≤ saved without this entry. Update the entry. If a completed goal falls below target, it becomes active.
- **Delete entry:** delete it. The goal stays even if saved becomes zero.
- **Delete goal:** delete the goal and cascade its entries.
- **Undo add or withdraw:** restore the exact previous row state in one transaction. If the goal was deleted in the meantime, do nothing and hide Undo. Snackbars do not survive a process restart.
- **Add goal with starting amount:** create the goal and its starting entry in one transaction. Starting amount must be between zero and target. If it equals the target, the goal starts completed.

**Goal-reached moment:** trigger it once when a transaction moves saved from below target to at or above target, except when the target itself was lowered by an edit. Trigger it for add, starting amount equal to target, edit upward across target, or undo of a withdrawal that crosses back up. Do not trigger it when opening an already completed goal.

**Concurrent edits:** only one screen writes at a time in normal use, but all writes still run in Room transactions and read the latest saved amount. A second withdraw that would go below zero fails safely with an inline message.

### 8.7 Reminder rules

- One optional weekly reminder for the whole app. Default off.
- Fire only when at least one active goal exists. If every goal is completed or there are no goals, skip that week silently.
- Notification title: “Time to save?” Text: “A small step today counts. Add to a goal when you can.” Do not show amounts, goal names, or notes in the notification. This keeps lock-screen previews private.
- Tap opens Home. No deep link to a goal is needed in v1.
- Use WorkManager one-time work for the next local occurrence, then schedule the following week from the worker. WorkManager survives reboot. It is not an exact alarm, so a reminder may arrive a little late when the phone is in deep sleep. Do not request exact-alarm permission.
- On reminder settings change, timezone change, or time change, cancel the unique work and schedule the next occurrence. On “Delete all data”, cancel it.
- Ask for notification permission on Android 13 and up only when the switch is turned on. If permission is denied or later removed in system settings, show the switch off and an “Open system settings” action.

## 9. Data model and storage

### 9.1 Room database tables

Use Room as the single local source of truth. Export the schema and keep migration tests from version 1 onward.

**`goals`**

| Column | Type | Rules |
| --- | --- | --- |
| `id` | TEXT | Primary key. UUID string made on the device |
| `name` | TEXT | Not null, 1–60 characters after trim |
| `target_amount_minor` | INTEGER | Not null, greater than zero |
| `target_date_epoch_day` | INTEGER | Nullable. Local calendar day |
| `note` | TEXT | Nullable, up to 200 characters |
| `icon_key` | TEXT | Not null. Key from the curated icon list |
| `accent_key` | TEXT | Not null. Key from the curated accent list |
| `created_on_epoch_day` | INTEGER | Not null. Local day created |
| `created_at` | INTEGER | Not null. UTC milliseconds |
| `updated_at` | INTEGER | Not null. UTC milliseconds |

**`contributions`**

| Column | Type | Rules |
| --- | --- | --- |
| `id` | TEXT | Primary key. UUID string |
| `goal_id` | TEXT | Not null. Foreign key to `goals.id`, `ON DELETE CASCADE` |
| `amount_minor` | INTEGER | Not null, not zero. Positive = added, negative = withdrawn |
| `occurred_on_epoch_day` | INTEGER | Not null. Local calendar day |
| `note` | TEXT | Nullable, up to 100 characters |
| `created_at` | INTEGER | Not null. UTC milliseconds |
| `updated_at` | INTEGER | Not null. UTC milliseconds |

Indexes: `contributions(goal_id)`, `contributions(occurred_on_epoch_day)`, and `contributions(goal_id, occurred_on_epoch_day)`. Enable SQLite foreign keys.

### 9.2 Settings with DataStore

Store small settings in typed DataStore, not in the database.

| Key | Type | Default |
| --- | --- | --- |
| `onboarding_complete` | Boolean | false |
| `currency_code` | String (ISO 4217) | Phone locale currency, fallback USD |
| `theme_mode` | Enum: SYSTEM, LIGHT, DARK | SYSTEM |
| `dynamic_color` | Boolean | true |
| `reminders_enabled` | Boolean | false |
| `reminder_day_of_week` | Int (1–7) | Sunday, or locale-appropriate default |
| `reminder_hour` | Int (0–23) | 9 |
| `reminder_minute` | Int (0–59) | 0 |
| `app_lock_enabled` | Boolean | false |

Do not store the reminder’s next fire time as a permanent setting. Compute it from these values and the current timezone. Keep it only in WorkManager.

### 9.3 Queries and derived views

The repository combines database Flows and pure calculators. Keep SQL simple and compute presentation values in the domain layer.

- Observe all goals with their saved sum. Query can group contributions by `goal_id`; Room returns a row per goal with saved total and entry count.
- Observe one goal with its saved sum and entry count.
- Observe entries for one goal, ordered by entry date descending, then creation time descending.
- Observe activity between date ranges for filter chips and Insights. Compute month buckets in Kotlin from range-bounded lists. This avoids SQLite date and timezone traps and keeps tests easy.
- Observe goal count to decide whether currency is locked.
- Observe settings and goals together for Home and reminder state.

Expected data size is small: one person, tens of goals, and thousands of entries at most. Do not add pagination in v1. Use stable keys in `LazyColumn`. Revisit paging only if real data shows a need.

## 10. Technical architecture

### 10.1 Stack

Use one Android app module at first. Split into Gradle modules only when build time or team size makes it useful.

| Concern | Choice | Why |
| --- | --- | --- |
| Language | Kotlin | Standard for Android and Compose |
| UI | Jetpack Compose with the Compose BOM | Declarative UI that adapts well to window size changes |
| Design system | Current stable Compose Material 3 with Material 3 Expressive support; Material Symbols icons | Matches the UI plan and Android guidance |
| Navigation | Navigation 3 with type-safe `NavKey` routes | Current Compose-first navigation library from Android |
| Adaptive layout | Material 3 Adaptive navigation components and `ListDetailSceneStrategy` | Switches navigation and panes by window size |
| Local data | Room with KSP, exported schema | Reliable, observable local database |
| Settings | Typed DataStore | Safe storage for small settings without blocking UI |
| Async | Kotlin Coroutines and Flow | Standard with Room, Compose, and ViewModels |
| Dependency wiring | Hilt with KSP, including WorkManager integration | Clear wiring for ViewModels, repositories, and workers |
| Reminder work | WorkManager | Survives reboot and follows system background limits |
| App lock | AndroidX Biometric | Uses the phone’s biometric or screen lock. No custom PIN storage |
| Build setup | Gradle version catalog | One place for versions and plugins |
| Tests | JUnit, coroutines test, Room test, Compose UI test, WorkManager test, screenshot tests | Cover math, data, UI flows, and layouts |

Set `minSdk` to 26 (Android 8.0) so `java.time` works without extra libraries. Compile and target the current stable Android SDK when the build starts. Use the current stable library versions, not versions copied from this plan. Use an application ID chosen for the real owner; `com.example.saving` is only a placeholder.

### 10.2 Layers

```text
UI layer
  Compose screens, reusable components, theme
  ViewModels expose immutable StateFlow<UiState> and a Channel for one-off effects
        |
        v
Domain layer
  Models: Goal, Contribution, GoalSummary, GoalStatus, InsightsRange
  Calculators: progress, status, monthly guide, totals, month buckets
  Use cases: one clear action or query each
        |
        v
Data layer
  SavingsRepository: transactional goal and entry writes, combined Flows
  SettingsRepository: DataStore reads and writes
  Room DAOs and entities, DataStore serializer

App services
  ReminderScheduler and ReminderWorker
  AppLockManager (biometric or device credential gate)
  Backup rules, notification channel
```

The domain layer is pure Kotlin with no Android UI imports. It holds the rules in section 8 and is easy to unit test. Repositories hide Room and DataStore from ViewModels. UI never calls a DAO directly.

### 10.3 Data flow and state

Use unidirectional data flow:

1. The user acts on a screen, for example taps “Add $50.00”.
2. The screen sends the action to its ViewModel.
3. The ViewModel validates form input, then calls one use case.
4. The use case calls the repository. The repository writes in a Room transaction.
5. Room emits new query results. Repositories combine and map them into domain models.
6. The ViewModel maps models to an immutable UI state. Compose redraws only what changed.
7. One-off results (snackbar, navigate, goal-reached sheet) go through a Channel and are collected with lifecycle awareness.

Rules:

- Screens are stateless where possible. Pass state down and callbacks up. Preview screens with sample data.
- Collect state with lifecycle awareness. Do not run Room queries or money math inside composables.
- Keep filters, selected goal, form drafts, and scroll position in ViewModel or saved state so rotation and window resize keep them.
- Use transient snackbar state only for short messages. Undo holds the deleted or changed row in memory, not in the database.
- If a transaction fails, keep the sheet or form open and show an inline message. Never show a success snackbar for a failed write.

### 10.4 Suggested package layout

```text
app/src/main/java/<appId>/
  SavingApplication.kt
  MainActivity.kt
  data/
    local/          Room entities, DAOs, converters, database
    preferences/    DataStore keys and serializer
    repository/     SavingsRepository, SettingsRepository
  domain/
    model/          Goal, Contribution, GoalSummary, enums
    calculator/     Money, GoalProgress, GoalStatus, MonthlyGuide, Insights
    usecase/        CreateGoal, AddMoney, WithdrawMoney, ObserveHome, ...
  ui/
    theme/          Color, Type, Shape, Theme
    components/     MoneyText, GoalCard, Progress, StatusChip, EmptyState, GoalIcon
    navigation/     NavKeys, AppNavDisplay, top-level destinations
    welcome/  home/  goals/  goaldetail/  goalform/  entrysheet/
    activity/  insights/  settings/
  reminders/        ReminderScheduler, ReminderWorker
  security/         AppLockManager
  di/               Hilt modules
```

Each feature package has its screen, ViewModel, UI state, and small private composables. Shared visual parts live in `ui/components`. Do not make a shared component before a second screen needs it.

### 10.5 Testing seams

- Inject a `Clock` and timezone provider. Never call `LocalDate.now()` or `System.currentTimeMillis()` directly in domain code. This lets tests cover month ends, leap years, timezone changes, and due-soon boundaries.
- Inject a currency formatter and parser. Unit tests cover zero-decimal, two-decimal, and three-decimal currencies.
- Inject a reminder scheduler interface so Settings and ViewModel tests do not need real WorkManager.
- Put app lock behind an interface so UI tests can use a fake gate. Real biometric prompts are checked manually.
- WorkManager tests use a test driver and a fake clock. Notification tests use a fake channel and worker input.

### 10.6 Reminder implementation

- Create one notification channel: “Savings reminders”, importance default. Do not create it until reminders are first enabled, or create it silently at startup without prompting.
- Scheduler computes the next local date for the chosen weekday and time. If that time already passed this week, use next week.
- Enqueue unique one-time work under a fixed work name with `ExistingWorkPolicy.REPLACE`. Worker posts the notification only if an active goal exists, then schedules the next week’s work.
- Reschedule on `ACTION_TIMEZONE_CHANGED`, `ACTION_TIME_CHANGED`, app start if work is missing, and when reminder settings change. Do not rely only on a boot receiver; WorkManager persists its own work.
- Notification tap uses a `PendingIntent` to open `MainActivity` at Home. Use immutable flags and the app’s normal back stack.
- Permission flow: helper dialog explains why, then the system permission request on Android 13+. If denied, leave the setting off and offer “Open system settings”.

### 10.7 Privacy, security, and backup

- **No internet permission.** Do not add `android.permission.INTERNET`. No analytics, ads, crash upload, or remote config SDK. Verify the merged release manifest in CI or a Gradle check.
- **No account.** No email, name, phone number, or contacts. No sign-in screen.
- **No sensitive logs.** Never log goal names, notes, or amounts. Remove debug logging of data before release.
- **App lock is a gate, not encryption.** Android file-based encryption protects app files at rest on the device. App lock stops casual access to the UI. Say this clearly in Settings. Do not claim the database is encrypted by the app.
- When app lock is on, set `FLAG_SECURE` so screenshots are blocked and the app preview is hidden in recent apps. Remove it when app lock is off.
- Lock when the app goes to the background. Do not re-lock for a configuration change. Provide a retry state if authentication is cancelled; do not lock the user out of the system settings fallback.
- **Backup:** enable Android Auto Backup. Include the Room database and DataStore files. Exclude cache and temporary files. Provide both legacy `fullBackupContent` and Android 12+ `dataExtractionRules`. Do not write custom cloud backup in v1.
- **Delete all data:** clear Room tables, clear DataStore or reset it to defaults, cancel unique reminder work, remove notifications, and return to Welcome. Show that a Google cloud backup copy may remain until it expires or the user removes it in Google backup settings.
- No clipboard action for amounts in v1. No sharing of goal data in v1.
- All user-facing text goes in string resources. Use `stringResource` and plurals. Support right-to-left layouts with start/end padding and no hard-coded left/right.

### 10.8 Performance

- Keep the database small and indexed. Run writes and reads off the main thread through Room suspend functions and Flows. Never block the main thread on disk or `NumberFormat` loops over large lists.
- Use immutable UI models with stable equality. Use `LazyColumn` with stable keys. Avoid passing large lists into every composable.
- For the Insights chart, compute month buckets in the ViewModel, not per frame. Use Canvas only for drawing bars and labels; expose the same data as text.
- Use Compose previews with sample data for each screen state and window size.
- Do not add a baseline profile or startup library in the first build. Add them after a real startup trace shows a need.

## 11. Accessibility and inclusive design

Accessibility is part of the build, not a final polish step. Follow Android’s mobile accessibility guidance and the Material accessibility guidance.

### Must-pass rules

- Text contrast is at least 4.5:1 for normal text and 3:1 for large text. Icons, progress tracks, and control edges are at least 3:1 against their background.
- All text uses `sp` and respects system font scale up to 200%. No fixed-height text containers that clip when text grows. Forms and cards wrap or scroll.
- Every touch target is at least 48dp by 48dp. Icon buttons get padding even when the icon is 24dp.
- Every action has a visible control. Do not rely on swipe, long press, or double tap only.
- TalkBack order follows visual order: top app bar, total card, section title, goal cards, FAB, navigation bar.
- Icons that do something have a content description that names the action, such as “Settings” or “Add money to Trip to Japan”. Decorative icons use `null`.
- Do not write “button” in a content description. TalkBack already announces the role.
- Money rows are read as one clear phrase: “Added 50 dollars to Trip to Japan on 18 December. Note: weekly save.” Avoid reading the plus sign, icon, and amount as separate stops.
- Progress indicators announce name, current amount, target, and percentage. Example: “Trip to Japan, 40 percent, 1,200 dollars of 3,000 dollars”. When progress changes, announce the new percentage politely, not a long paragraph.
- An error under a field is linked to that field and announced when it appears. Set an error state on the field, not only red text.
- Charts have a text alternative. The “View as list” content is reachable by TalkBack and lists month, net, added, and withdrawn. The Canvas itself is hidden from accessibility to avoid duplicate noise.
- Empty states have a heading and one clear action. Do not use placeholder text as the only label.
- Snackbars can be dismissed by TalkBack actions and stay long enough to read. Never put essential information only in a snackbar.
- Dynamic colour and brand colours both pass contrast checks. The app never uses colour alone to show added vs withdrawn, status, or selection.
- When system animations are off, show end states at once. Avoid auto-playing looping decoration.

### Copy and tone

Use short, kind, plain words. Say what happened and what to do next.

| Avoid | Use instead |
| --- | --- |
| “You failed your savings goal.” | “A little behind. Add a small amount when you can.” |
| “Invalid input.” | “Enter an amount greater than zero.” |
| “Insufficient funds.” | “You can withdraw up to $120.00.” |
| “Error 500.” | “Could not save your entry. Try again.” |
| “No data.” | “No saving history for this period yet.” |
| “Are you sure?” | “Delete Trip to Japan? This also deletes 4 entries.” |

### Localisation

- v1 ships in English with all strings in resources. Keep translations easy to add later.
- Format dates and numbers with the user’s locale, not hard-coded patterns.
- Support right-to-left layout. Use start/end padding and mirror icons that show direction.
- Do not concatenate translated sentences from pieces. Use full sentences with placeholders and plurals.

## 12. Edge cases checklist

Each row needs a defined result and at least one test where practical.

| Case | Required result |
| --- | --- |
| No goals | Home, Goals, Activity, and Insights each show their own empty state. FAB on Home hidden. |
| Goal with zero saved | Appears in Active. Detail shows 0% and “No money added yet”. Withdraw disabled or blocked with a clear message. |
| Saved equals target | Goal is Completed. Progress reads “Goal reached”. Remaining is zero. Month guide hidden. |
| Saved above target | Goal is Completed. Show extra saved. Progress bar stays full. Real percentage not shown above 100. |
| Target lowered below saved | Goal becomes Completed quietly. No goal-reached celebration. Extra saved shown. |
| Target raised above saved | Goal becomes Active again. Status and monthly guide recompute. |
| Withdraw exactly saved | Allowed. Goal returns to 0 saved and stays Active. |
| Withdraw more than saved | Blocked inside the transaction. Inline message names the maximum. No row written. |
| Goal with no deadline | Status “No deadline”. No on-track or monthly guide. |
| Deadline today, not complete | Status “Due soon”, copy “Due today”. Days left = 0. |
| Deadline in the past, not complete | Status “Past due”. Show days overdue. No monthly guide. Date can be changed to today or later. |
| Deadline far away | Monthly guide uses ceiling months; show “About [amount] per month”. |
| Leap day, month end, year end | Use `java.time`; tests cover 29 Feb, 31 Dec to 1 Jan, and DST transition dates. |
| Entry dated last day of month | Counts in that month for Home and Insights. |
| Entry date changed to another month | Home net and Insights move the amount to the new month at once. |
| Timezone or manual clock change | Entry dates stay on their calendar day. Reminder is rescheduled for the new local time. |
| Phone locale changes | Money and dates reformat. Stored amounts and currency code do not change. |
| Zero-decimal or three-decimal currency | Parser, formatter, and minor-unit math use the currency’s fraction digits. |
| Very large amount or long name | Validation prevents overflow. Name wraps on cards and truncates with ellipsis in the top app bar. |
| Delete last goal | All money disappears; Home returns to empty state. Currency unlocks in Settings. Reminder work is cancelled. |
| Undo after goal was deleted | Undo is hidden or does nothing. No crash and no orphan entry. |
| Double tap on Save or Add | Button disables while the write runs, or the operation is idempotent. Only one row is created. |
| Process killed with a sheet open | Draft is lost unless saved. No partial goal or entry is written. On reopen, Home reflects only committed data. |
| Notification permission denied | Reminder switch stays off. Show “Open system settings”. Never ask again on every launch. |
| Biometric lockout or no screen lock | Explain that app lock needs a phone screen lock. Offer system settings. App remains usable without app lock if setup fails. |
| Backup restored on a new phone | Database and settings restore. Reminder work is rescheduled on next app start. App lock still uses the new phone’s screen lock. |
| Storage full or database write fails | Keep the form open. Show “Could not save. Check phone storage and try again.” Do not show success. |
| Font scale 200% | All text, buttons, and chips remain reachable. Nothing is clipped under the navigation bar. |
| Negative net month in Insights | Bar goes below the zero line in error colour, with a minus sign and text value in the list. |

## 13. Quality plan

### Unit tests (domain)

Cover the section 8 rules with a fixed clock and timezone:

- Money parse and format for USD, EUR, JPY, KWD or another three-decimal currency; invalid input; negative input; too many decimals; amount too large.
- Progress percent, cap, remaining, extra, totals across goals.
- Status order and each boundary: target reached, past due, due today, due in 14 days, due in 15 days, no deadline, created today, on-track tolerance.
- Monthly guide: 31-day boundary, 32 days, rounding up to minor unit, zero remaining.
- Month buckets for 3, 6, and 12 months, partial current month, negative net, year boundary.
- Every transaction precondition that does not need the database.

### Database and repository tests

Use an in-memory Room database:

- Create, edit, and delete goal. Cascade removes entries.
- Add and withdraw update saved total from the sum, not a stored balance.
- Over-withdraw and edit that makes balance negative are rejected without partial writes.
- Lowering target completes a goal; raising it reopens it; withdrawal reopens it.
- Currency lock turns on with the first goal and off after the last goal is deleted.
- DataStore reads defaults and writes settings correctly.
- Migration tests for every schema version after v1. Export schemas in version control.

### UI and navigation tests

Use Compose UI tests for these happy paths and key failures:

1. Welcome → choose currency → empty Home → create goal → Goal detail → add money → Home total and goal progress update.
2. Home → Add money → pick goal → amount → snackbar Undo → Undo restores totals.
3. Goal detail → Withdraw → valid amount; over-withdraw is blocked with inline message.
4. Edit and delete an entry; totals update. Delete goal confirms and returns to Goals list.
5. Insights range chips change the summary and list; text alternative matches chart data.
6. Compact, medium, and expanded windows: bottom bar vs rail; Goals list-detail selects and keeps detail when shrinking.
7. Rotation or resize keeps filter, form draft, and selected goal.
8. Reminder switch permission flow with a fake permission and scheduler.

### Visual and manual checks

- Host-side screenshot tests for each main screen in light and dark, compact and expanded, plus 200% font scale and a long-name sample.
- Manual check with TalkBack on the core loop: create goal, add money, withdraw, edit entry, delete goal, change settings.
- Manual check with Accessibility Scanner on every main screen. Fix critical and serious findings.
- Manual check of reminders on a real device if possible: enable, receive, tap, turn off, reboot, change timezone. Emulator checks cover the scheduler logic.
- Manual backup and restore check with a test Google account if possible. If not possible, verify backup rules via Android tooling and state that cloud restore was not tested.
- Check the release merged manifest has no `INTERNET` permission and no unexpected SDK receivers or providers.

### Pull request checklist

- Domain rules covered by tests for changed behaviour.
- No hard-coded colours, text, or dimensions outside theme and resources.
- Content description checked for new icons and controls.
- Empty, loading, and error states present.
- Light/dark and compact/expanded previews or screenshots updated.
- No sensitive data in logs.

## 14. Delivery plan

Estimate for one Android developer with part-time design and QA help: about 7 weeks, with a realistic range of 6–8 weeks. A solo developer who also does design and QA should add 1–2 weeks.

| Week | Work | Exit check |
| --- | --- | --- |
| **1 — Design and foundation** | Lock product decisions, name, app ID, seed colour. Build key wireframes in Figma with the official Material 3 kit. Create project, version catalog, theme, navigation shell, CI that builds and runs tests. | App opens with themed empty Home, four tabs, adaptive navigation shell. Theme preview passes light/dark contrast check. |
| **2 — Goals and money core** | Room schema, DAOs, repositories, domain calculators. Create/edit/delete goal. Add/withdraw/edit/delete entry. Transactions and undo. Home and Goal detail with real data. | Unit and database tests for section 8 pass. Core loop works on a phone. |
| **3 — Lists and history** | Goals filters, Activity with filters and date groups, empty and error states, snackbars, confirmation dialogs, Momentum forms with validation. | Navigation tests and core UI tests pass. No known money bugs. |
| **4 — Insights and adaptive layout** | Insights range chips, chart, text list. Expanded rail, Goals list-detail with Navigation 3, medium horizontal navigation, state keeping across resize. | Compact, medium, and expanded screenshots reviewed. Goal detail stays open when window shrinks. |
| **5 — Settings and system features** | Appearance, currency lock, reminders with WorkManager, permission flow, app lock, Auto Backup rules, delete all data, About. | Reminder and app-lock checks pass. Release manifest has no internet permission. |
| **6 — Accessibility and polish** | TalkBack and large-text passes, 200% font and long names, Motion springs and reduced motion, completion moment, performance check, screenshot coverage. | Core flows pass TalkBack. No critical or serious Accessibility Scanner findings. All section 12 cases checked. |
| **7 — Beta and release prep** | Internal testing, fix top bugs only, store listing assets, privacy policy, Data Safety form, release build, sign-off. | Build is stable for a week of test use. No open blockers. Store requirements met. |

### Milestones

- **M1 — Working core (end of week 2):** a person can create a goal and add, withdraw, and see correct totals.
- **M2 — Feature complete (end of week 5):** all v1.0 features exist and work in compact and expanded windows.
- **M3 — Release candidate (end of week 6):** accessibility and quality checks pass.
- **M4 — Release (week 7):** beta feedback fixed, store package ready.

### Definition of done for v1.0

- Every v1.0 scope item works, or is openly moved to v1.1 with the cut line applied.
- Section 8 rules have unit tests. Core database transactions have tests.
- Five core UI flows pass: create goal, add money with undo, withdraw with over-withdraw block, edit/delete entry, delete goal.
- TalkBack, font scale 200%, light/dark, and compact/medium/expanded checks pass.
- No `INTERNET` permission. No ads, tracking, or account code.
- Auto Backup rules are in place. Delete all data works and cancels reminders.
- A release build installs, opens, and completes the core loop on a clean emulator.
- Privacy policy and Data Safety answers match what the app really does.

## 15. Risks and mitigations

| Risk | Why it matters | Mitigation |
| --- | --- | --- |
| Manual entry feels like work | People stop logging and the totals become wrong | Two-tap add flow, optional note, optional weekly nudge, Undo, no forced fields beyond amount and date |
| Money or date bugs | Trust is lost at once | Integer minor units, injected clock, transaction tests, section 12 checklist, no stored balances |
| Scope creep into budgeting or bank sync | Delays v1 and adds security risk | Keep the non-goals list visible. Bank sync and spending tracking are separate products |
| Data loss on a new phone | Local-only data can vanish with the device | Auto Backup in v1, CSV export in v1.1, clear backup note in Settings |
| Adaptive layout bugs | Tablets and foldables break flows | Use Material 3 Adaptive components. Build compact and expanded previews from week 1. Test the section 12 resize cases |
| Accessibility regressions | Users cannot read or operate the app | Accessibility in the pull request checklist, TalkBack tests each week, screenshot tests at 200% font |
| Reminder annoyance | Too many prompts cause uninstalls | Off by default, one reminder a week, skipped when no active goals, no amounts in notifications |
| False sense of security | “App lock” can be mistaken for encryption | Say clearly in Settings that it is a UI gate and device encryption protects files |

## 16. Launch checklist

- Choose final app name, application ID, launcher icon, and signing key. Keep the key safe and backed up.
- Publish a privacy policy that matches the offline design and the Auto Backup note. Google Play requires a privacy policy link even for apps that collect little or no data.
- Complete the Play Console Data Safety form from the real manifest and SDK list. Do not copy answers from a template.
- Complete content rating and all current Play Console requirements, including any closed-testing rule that applies to the account type.
- Store listing screenshots: phone portrait, phone landscape if supported, and tablet or foldable. Show Home, Goal detail, Insights, and the completion moment. Do not show real personal data.
- Test a clean install from the release track. Test update over the previous build if one exists.
- Check the release manifest for no internet permission and no unexpected libraries.
- Prepare support contact and a short FAQ: Where is my data? How do I restore? Why can I not change currency? Why did my reminder arrive late?
- Tag the release in git after the user or owner approves. Do not push or publish without that approval.

## 17. Defaults chosen in this plan

These are reasonable defaults, not open blockers. Change them before coding if a different direction is wanted.

| Decision | Default in this plan |
| --- | --- |
| Product type | Savings goals tracker with manual entries. Not a spending budget |
| Platform | Native Android first, with phone, foldable, and tablet layouts |
| Account and cloud | No account, no sync, no bank link. Local database plus Android Auto Backup |
| Money model | One currency per app, fixed while goals exist. Integer minor units |
| Entries | Add and withdraw, editable and deletable. Dates can be backdated, not future-dated |
| Main navigation | Four tabs: Home, Goals, Activity, Insights. Settings from Home |
| Visual direction | Material 3 Expressive with a calm teal or green seed, wallpaper colours by default |
| Reminders | One optional weekly reminder, off by default |
| App lock | Optional phone biometric or screen lock, off by default |
| Release scope | v1.0 as listed. CSV export, archive, and widget in v1.1 |
| Price | Free in v1, no ads or purchases |
| Language | English in v1, built ready for translation and right-to-left |

## 18. Sources

All UI and platform choices above come from current official Android and Material Design guidance, read on 18 December 2026.

1. Android Developers — Design & Plan: https://developer.android.com/design
2. Android Developers — Material Design 3 in Compose: https://developer.android.com/develop/ui/compose/designsystems/material3
3. Material Design — Start building with Material 3 Expressive: https://m3.material.io/blog/building-with-m3-expressive
4. Android Developers — Get started with adaptive apps: https://developer.android.com/develop/ui/compose/layouts/adaptive
5. Android Developers — Use window size classes: https://developer.android.com/develop/ui/compose/layouts/adaptive/window-size-classes
6. Material Design — Navigation bar guidelines: https://m3.material.io/components/navigation-bar/guidelines
7. Android Developers — Navigation bar in Compose, including flexible navigation bar: https://developer.android.com/develop/ui/compose/components/navigation-bar
8. Android Developers — Navigation 3: https://developer.android.com/guide/navigation/navigation-3
9. Android Developers — Material list-detail recipe with `ListDetailSceneStrategy`: https://developer.android.com/guide/navigation/navigation-3/recipes/material-listdetail
10. Android Developers — Principles of navigation: https://developer.android.com/guide/navigation/navigation-principles
11. Android Developers — Mobile accessibility guidance: https://developer.android.com/design/ui/mobile/guides/foundations/accessibility
12. Android Developers — Make apps more accessible: https://developer.android.com/guide/topics/ui/accessibility/apps
13. Android Developers — Onboarding guidance: https://developer.android.com/design/ui/mobile/guides/patterns/onboarding
14. Android Developers — Predictive back design: https://developer.android.com/design/ui/mobile/guides/patterns/predictive-back
15. Android Developers — App architecture: https://developer.android.com/topic/architecture/intro
