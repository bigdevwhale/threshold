# Changelog

<!--
Telegram: end each version's section with a hidden block for the StillCraft chat. Start it with a
line "<!-- tg", then 2-4 short lines in Russian for users (what is new, what is fixed), no markdown,
then close it like any HTML comment. The release notes carry it, and the chat bot posts those lines.
-->

## [1.2.0] - 2026-12-24

### Added
- **Three new worlds (#5)**, found as different finds pile up: the Library of Clouds for reading (15), the Giant's Kitchen for breakfast and recipes (25) and the Star Station for study and languages (35). Each has its own scene, two residents and six finds. If you already have enough finds, they're open right after the update.
- The morning a new world opens, the screen after the step shows it.
- Books, recipes and lessons go to the new worlds by themselves, once those are open.

### Changed
- The map of worlds has a new layout, with the names of the worlds clear of the lines.

<!-- tg
Три новых мира: Библиотека облаков – для чтения, Кухня великана – для завтрака, Звёздная станция – для учёбы и языков
Они открываются, когда наберётся 15, 25 и 35 разных находок. Если столько уже есть, миры будут открыты сразу после обновления
В каждом свои жители и шесть находок, две из них редкие
-->

## [1.1.1] - 2026-11-13

### Fixed
- A link without http(s):// in front («music.yandex.ru/album/…», «youtu.be/…») was silently ignored: "Paste from clipboard" did nothing and Save stayed off (#4). Such an address now counts and gets https:// added, in the link and radio forms and when shared to the app.
- "Paste from clipboard" says so when the clipboard holds no link, instead of doing nothing.

<!-- tg
Исправлено: ссылки без https:// в начале (например, music.yandex.ru/…) теперь принимаются – раньше «Вставить из буфера» молча ничего не делала.
-->

## [1.1.0]

- Events through the day: besides the morning, any number of events at their own times on the days you choose. A notification comes on time and a tap opens the app, link or file; a radio starts by itself. They don't depend on the morning alarm.
- A home-screen widget: the arch onto the next morning's world, its time, and the events still ahead today.
- Files from the phone: a song, an audiobook or a workout video can be a step of the morning or an event, opened in your player.
- Fixed: adding a link (an audiobook or yoga from YouTube) switched a world chosen by hand to the City of Dispatches. A world you picked now stays, and a link that says nothing about its world no longer picks one.

<!-- tg
Теперь в день можно добавить несколько событий: в шесть – приложение для голодания, вечером – книгу или фильм. В нужное время придёт уведомление, нажмёте – и всё откроется.
Появился виджет: арка в завтрашний мир, время будильника и что ещё сегодня.
Можно добавить свой файл с телефона – музыку, аудиокнигу, видео.
Исправлено: мир, выбранный вручную, больше не меняется сам на «Город депеш», когда добавляете ссылку с YouTube.
-->

## [1.0.1]

- Russian: plainer wording about closing the day and the finds («портал откроется широко» and the like are gone).

<!-- tg skip -->

## [1.0.0]

The first version.

- A morning for each day of the week: its own time, and what opens – an app, a link (a video, playlist, album or film, in its own app) or a radio station played by the alarm itself. Steps chain.
- Spotify playlists and Yandex Music albums start playing at once; links shared from other apps go straight into a day.
- The portal: an arch onto six worlds drawn in code; the alarm is a synthesized hum with bells that rises slowly. Trace a circle to hold the portal open, then step through – or let a day open by itself.
- Finds: six per world, two rare; closing the day in the evening widens the portal, snoozing narrows it. Worlds level up, residents appear, the arch's frame is rebuilt.
- The morning journal: how waking up went, mornings at the first ring, which world wakes you best.
- Holidays, vacation, «don't wake me tomorrow», the wild portal from the «someday» list, «time to go» after the morning.
- «Will it ring?»: what the phone must allow, including Xiaomi's autostart.
- English and Russian.

<!-- tg
Новый будильник: утром он сам открывает то, что вы выбрали на этот день, – новости на YouTube, плейлист в Яндекс Музыке или Spotify, радио или фильм.
Обведите пальцем круг, шагните в портал – и всё уже играет. А можно ничего не трогать: приложение откроется само.
Кто встаёт с первого звонка, приносит из миров находки, а журнал покажет, с чем вам легче всего просыпаться.
-->
