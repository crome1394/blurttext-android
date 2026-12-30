# Changelog

## Unreleased

- Computer inbox: it comes back by itself after the phone's Wi-Fi drops for a few seconds, after the phone's address changes, and after BlurtText updates. Before, it stayed on Reconnect, and a short drop could also keep the phone's processor busy. If Android stops it, opening BlurtText starts it again; you no longer have to open its page.
- The new-message dot on the app icon no longer appears just because the computer inbox is running.
- Reading or deleting a conversation on the computer clears its notification on the phone, and moving one to Trash on the phone clears it too.
- A text for a conversation you left open now notifies you when the app is in the background, instead of being marked read unseen.
- The "Scheduled message sent" notification no longer puts a dot on the app icon.
- A picture message that never downloaded no longer shows as unread.
- Picture messages with a blocked keyword are marked read, as texts already were.

## 0.1.15

- Tap a reaction on a message, on the phone or in the computer inbox, to see who left each one.
- Emoji reactions sent as 👍 to “…” (and taken back as Removed 👍 from “…”) now land on the message they quote instead of showing as their own bubble, on the phone and in the computer inbox.

## 0.1.14

- Groups list whoever started them first, in bold, with their photo, on the phone and in the computer inbox.
- Deleting, archiving, or blocking a conversation asks first, on the phone and in the computer inbox.
- Computer inbox: Delete moves a conversation to the phone's Trash, with Undo, instead of erasing it.
- Computer inbox: Archive and Block in the conversation's ⋮ menu and each row's ⋮ menu.
- Visual voicemail setup texts from the carrier (such as AT&T's `GET?c=ATTV:…`) no longer show as a conversation.
- Appearance: color palettes are outlined chips with light and dark swatches, as in the FreshRSS app; Wallpaper is a chip in that row instead of a separate switch, and Theme uses chips.
- Computer inbox: an open tab reloads itself after the phone app updates.

## 0.1.13

- Computer inbox: a group conversation is named for all its members, without your own number, instead of for whoever wrote last, and its header says how many people are in it.
- Computer inbox: each received message in a group shows who sent it, and groups have a people icon.

## 0.1.12

- Schedule a text from the computer inbox: the clock in the message box offers later today, tonight, tomorrow morning, or any date and time. It uses the phone's own scheduler, so it shows under Scheduled on both and can be cancelled from either. Text only, as on the phone.
- The date line in a conversation always shows the year, on the phone ("Wed, Dec 16, 2026, 3:04:07 PM") and in the computer inbox ("Wed, Dec 16, 2026").
- Each conversation in the computer inbox has a ⋮ with the same options as right-click: Pin, Mark as read, and Delete.
- Conversation rows in the computer inbox have squarer corners, like the phone's.

## 0.1.11

- Switching conversations in the computer inbox is close to instant: recent conversations are kept in the browser tab's memory (never saved to disk) and the top of the inbox is fetched in the background, while the phone is still checked for changes each time.
- The computer inbox's new-message button is called Compose again, now a compact filled button like Google Messages' Start chat.
- Scrolling up in a conversation in the computer inbox is no longer undone when a message arrives.

## 0.1.10

- Long-press a message for Select text, to copy just part of it, and for a row per password, login code, street address, email, phone number, and link in it, each with Copy and, where it fits, Open in maps, Call, Send email, or Open. Codes and passwords are copied as sensitive, so Android 13+ hides them in the paste preview.
- A house number or ZIP code near the word "password" is no longer offered as a login code; the bubble offers Copy password instead.
- Color palettes are the FreshRSS Android ones: Liquid amber, Liquid glass, Liquid ice, Ink, Solid dark, Deep ocean, Tokyo Night (the new default), Catppuccin, Nord, Gruvbox, Rosé Pine, and Solarized. Your earlier palette moves to the nearest new one. Wallpaper colors are still a separate switch.
- The computer inbox looks like Google Messages for web, with rarely used buttons tucked into ⋮ menus, and a long last message no longer runs past the edge of its conversation in the list.

## 0.1.9

- Texting a number from another app works again. Tapping the message button in a phone app (or any smsto: link) opened BlurtText, which then closed at once: reading a message body from a link like smsto:5550100 crashed it.

## 0.1.8

- Replying to a group from the computer inbox reaches the whole group as one MMS, as it does on the phone. It used to see only the latest sender and send text to each person as a separate SMS.
- Groups show as groups in the computer inbox, and the people panel lists every member instead of one number.
- Computer-inbox sends use the phone's own sending code, so your number is left out of group replies.

## 0.1.7

- Blocking a conversation works on Pixel and other stock Android phones. It failed with "no such column: archived", because stock Android has no way for an app to archive a thread, so the thread stayed in the inbox and unread. BlurtText now keeps its own list of archived conversations. Conversations archived on Samsung phones stay archived.
- Archive, and archiving new texts from blocked numbers, work on those phones for the same reason.
- Unarchiving from the computer inbox uses the same list.

## 0.1.6

- The chosen app icon is used on the home screen, the recent-apps card, message and computer-inbox notification accents, and the computer inbox tab. Android's App info screen and the default-SMS chooser always show the original icon, because apps cannot change those.
- The swipe colors use the theme instead of fixed red and green, the Nord dark error color is readable, and palette swatches have an outline so dark ones show on a dark page.
- Settings has a Permissions page: every permission, why BlurtText needs it, whether it is on, an Allow button, and Open settings for when Android stops asking. Approximate-only location is called out.
- About has a Privacy statement: no ads, analytics, telemetry, tracking, or spyware, and the four times BlurtText goes online. See [PRIVACY.md](PRIVACY.md).
- Backups include picture messages and their photos, videos, and audio, in one ZIP file saved with the system "Save as" screen. Restore keeps read state, sent and failed status, and conversation dates, skips messages already on the phone, and still reads older JSON backups. See [docs/backup.md](docs/backup.md).
- Every theme keeps button, bubble, and link text readable in light and dark mode. Sheets, menus, and fields use the theme colors instead of a lavender default, settings pages follow the theme instead of black, and dark mode no longer flashes white on launch.
- With three-button navigation, the inbox footer and the conversation composer sit above the Back, Home, and Recents buttons instead of under them.
- When Location is off or only approximate location is allowed, the computer inbox says so and offers a button for the setting, instead of showing no network and no QR code.
- Fixed a crash on Android 12 and later when Wi-Fi dropped while the computer inbox was on, and a second crash when Android restarted the app in the background.
- The computer address is https://blurttext.local and the port. Computers look up .local names on the Wi-Fi, so the name now opens without a DNS entry. The old blurttext.lan name never reached the phone.

## 0.1.5

- About and the test-APK link open the renamed github.com/crome1394/blurttext-android project.
- A shared file that hides the message store or the contact store behind a user folder is refused.
- Release builds are reproducible, ready for F-Droid.

## 0.1.4

- An update keeps the computer inbox certificate. If that certificate cannot be opened, the inbox creates a new one and the browser accepts it once.
- A shared file from the message store or the contact store is refused.
- The sideload file is a signed release build.

## 0.1.3

- The name is BlurtText on the phone, in settings, in notifications, and in the browser inbox.
- A like, love, or other reaction is shown on the original message.
- Swipe to delete, or to mark a thread read or unread, once the row has crossed about a quarter of the screen. A read thread offers Mark as unread. An unread thread offers Mark as read.
- New message opens in a card over the screen behind it.
- The computer inbox groups conversations with the same Group conversations setting as the phone.
- The computer address is https://blurttext.lan and the port.
- The install id is app.crome1394.blurttext. Kotlin code stays in app.messages.
- About opens https://github.com/crome1394/BlurtText.
- Footer icons grow with the footer height and sit at the top of the bar.
- A group reply that arrives with only the sender is filed on that person's recent group thread.

## 0.1.2

- The launcher name is BlurtText.
- The conversation list no longer draws a line between threads.
- The line under a name is the latest message. A picture label is used only when that message has no text.
- A group message stays in one thread. A reply goes to everyone in the group, and a reply from one of them comes back to that same thread.

## 0.1.1

- GIF tiles in the computer inbox load through the phone, so the pictures show in the browser.
- A text or picture sent from the computer inbox is saved in the conversation, including a text to your own number.
- The inbox filter has a Contacts heading above people and numbers.
- The composer offers a SIM choice only when more than one SIM is active.
- A new install starts from the current phone layout: Ocean, cyan launcher icon, striped inbox, search at the bottom, left swipe Delete, right swipe Unread, footer height 68, and Archive hidden on the ribbon. Dynamic color is off. The SIM chip and the sent/received line on each message are off.
- About links to the GitHub project, shows the Apache License 2.0, and links to the test APK.

## 0.1.0

- First published source. SMS and MMS, the conversation list, and the computer inbox.
- SMS and MMS through the system telephony provider, with no carrier-specific APN or MMSC.
- `minSdk` 26. Newer-only calls (role manager, carrier MMS limits, animated GIFs, dynamic color, the photo picker) are skipped or replaced on older releases.
- Inbox, conversation, swipe actions, ribbon, footer filter, themes, multi-SIM, scheduled texts, and a LAN computer inbox.
