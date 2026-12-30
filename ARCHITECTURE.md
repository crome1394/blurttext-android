# BlurtText architecture

BlurtText is the phone's default SMS and MMS app. The install id is `app.crome1394.blurttext`. Kotlin sources stay in the `app.messages` package. A computer on the same Wi-Fi can read and send through the phone. There is no account, and message bodies are not uploaded.

The launcher name, notifications, computer page, and browser inbox use BlurtText. This install id is separate from an older `app.messages` install, so settings and pairing do not move across. Set this app as the default SMS app after installing it. Source: [GitHub](https://github.com/crome1394/blurttext-android).

## Modules

`:app` is the phone UI, the default-SMS role, sending, and receiving.

`:lantext` is the computer inbox inside BlurtText. The Gradle build reads the pinned `external/lantext` submodule. It reads `../lantext` only when Gradle is started with `-Plantext.local=true`. `MessagesApp` extends `LanTextApp`, so the web server, GIF search, and MMS composer live in the same process. The screens and the browser call that inbox BlurtText.

## Screens

Jetpack Compose. `MessagesRoot` shows one main screen at a time. Settings and New message are cards over that screen. The grip on each card changes its height.

| Screen | Role |
| --- | --- |
| Inbox | Conversation list, search, filter, selection ribbon |
| Thread | One conversation and the composer |
| Compose | A new message, including several recipients, in a card over the screen behind it |
| Settings | Appearance, swipe actions, SIM, block list, backup, computer inbox, permissions, about, in a card |
| Archive, Blocked, Scheduled | The side lists |

Settings and drafts are in DataStore (`messages-local`). Pins, scheduled sends, and the KLIPY key live there too. So does the archived list: stock Android (Pixel) has no archived flag an app can write, because a thread update lands on the sms and pdu tables. A thread the provider already marks archived, as Samsung's does, also counts as archived. Messages themselves stay in Android's telephony provider.

`Theme.kt` builds every Material color role from a palette and picks or deepens text colors to reach 4.5:1 contrast. `ThemeContrastTest` checks all palettes in light and dark. Screens take colors from the theme, not fixed values.

## Backup

`BackupWriter` streams the SMS and MMS stores into a ZIP (`messages.json` first, then each attachment stored under `parts/`). `BackupRestorer` reads it back into the stores, skips messages already there, and re-dates each conversation afterwards. Both write straight to or from a document the user picks, so a large backup never needs a second copy. The format is in [docs/backup.md](docs/backup.md).

## Errors

Provider, radio, and file errors are caught through `util/attempt {}`, which returns a `Result` but lets coroutine cancellation and `Error`s through. Plain `catch (t: Throwable)` is not used.

## Sending

`ThreadScreen` and the new-message screen call `MessagesViewModel.send`. A reply inside a thread also asks `addressesFor` for the full recipient list, so a group reply is not cut down to the last sender.

`SendPipeline` then picks the transport:

- One recipient and no attachment: SMS through `SmsManager`, including multipart SMS. The row is inserted first and updated when the sent callback arrives.
- More than one recipient, or any picture, GIF, audio, or video: one MMS. Every recipient is a To address. The carrier MMSC, proxy, and size limit come from the phone. The sent message is stored on the thread for that set of people.

This phone's own number is removed from a group send. A message that has no other recipient, such as a text to yourself, is left unchanged.

## Receiving

SMS arrives at `SmsDeliverReceiver`, is written to the inbox, and posts a notification unless the sender is blocked or the body matches a blocked keyword. A text for the conversation on screen is marked read instead. `ActiveThread.visibleId` is that conversation and clears when the app leaves the screen; `ActiveThread.id` is the open one, which Trash cleanup leaves alone even in the background.

New messages and failures use the `messages` notification channel, the only one here that puts a dot on the app icon for a text. "Scheduled message sent" uses `sent`, and the computer inbox's ongoing notification uses `gateway_status`; both have the dot off. Android fixes a channel's dot setting when the channel is first created, so changing it needs a new channel id.

A picture message's download notice (`m_type` 130) is never counted as unread, because no conversation shows it.

MMS arrives as a WAP push at `MmsWapPushReceiver`:

1. `MmsNotificationParser` reads the download URL and the sender.
2. A placeholder row is inserted.
3. `SmsManager.downloadMultimediaMessage` fetches the PDU.
4. `MmsRetrieveParser` reads the picture or text and every To and Cc address.
5. Those addresses are stored on the message. The message is moved onto the thread for the whole group.

A one-to-one picture lists only this phone besides the sender. That stays a one-person thread. A group lists the other people as well. The thread is that set with this phone removed, so a later reply from any of them is the same set and lands in the same thread.

Some carriers deliver a group reply with only the sender filled in. While that person belongs to one group that has had a message in the last 12 hours, the reply is filed on that group thread. A plain SMS stays on the one-to-one conversation.

On startup, `repairGroupThreads` does the same move for recent messages that already have every recipient stored. It also learns this phone's number from one-to-one messages that name it as the only recipient for two different senders, and from the SIM when Android exposes that number. `READ_PHONE_NUMBERS` is requested for the SIM lookup.

A plain SMS is still a one-to-one conversation. Group replies that the carrier delivers as MMS join the shared thread.

## Conversation list

The list reads `content://mms-sms/conversations`. The line under the name is the newest message. Android keeps an attachment flag on the thread after any picture, and the snippet column is often blank after that, so the flag is not used as the preview. A picture, GIF, video, or audio label is shown only when the newest message has no text.

There is no divider between rows. A contact photo stays in the avatar.

## Computer inbox

The computer inbox is part of BlurtText. It binds on an allowed Wi-Fi network and serves the browser UI, which is also labeled BlurtText. The address is `https://blurttext.local` and the port (8743 unless it was changed). The numeric address on the phone still works. A new name issues a new certificate, so the browser warning appears again. The inbox list uses the phone's Group conversations setting. Each conversation lists every member of its thread, so a group shows as a group. A reply from the browser goes to the thread's members, and every browser send goes through `PhoneDesktop.send` into `MessagingRepository.sendBytes` and `SendPipeline`, the composer's own path: a group gets one MMS and this phone's number is left out. Archive and unarchive from the browser use the same archived list as the phone (`PhoneDesktop.archived` and `setArchived`). Delete from the browser moves the thread to the phone's Trash (`PhoneDesktop.moveToTrash`), and Schedule send creates the same `ScheduledMessage` and alarm as the phone's composer (`PhoneDesktop.schedule`). `PhoneDesktop.ownNumbers` passes this phone's numbers so a group's name leaves them out. Both the phone and the browser list a group's starter (the sender of its oldest picture message that is not a download notice) first. The phone must be the default SMS app before it can write messages. Reading a conversation in the browser clears its phone notification through `PhoneDesktop.conversationRead`.

`GatewayService` keeps the server running, and `GatewayController` decides when it may listen. When Wi-Fi drops, Android destroys the listening socket without closing it in Java, so `TlsAcceptServerSocket` treats a failed `accept()` as lost and the controller opens a new one. A failed start is retried a few times. The controller also checks again when a screen of the app opens (`ResumeCheck`), and `BootReceiver` starts the inbox after a restart or an app update.

## Build

Java 17 and Android SDK platform 36.

```bash
export JAVA_HOME=$HOME/tools/jdk-17
export ANDROID_HOME=$HOME/Android/Sdk
./gradlew :app:assembleDebug
```

The debug APK is `app/build/outputs/apk/debug/app-debug.apk`. `adb install -r` updates this install id. It does not replace an older `app.messages` app.

```bash
adb shell cmd role add-role-holder android.app.role.SMS app.crome1394.blurttext
```
