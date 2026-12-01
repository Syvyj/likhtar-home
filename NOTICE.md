# Likhtar Home

Copyright © 2026 Syvyj. Код поширюється за [GNU General Public License v3.0](LICENSE); у копіях і
похідних версіях це повідомлення й імена авторів мають лишатися.

Назва «Likhtar Home» (Ліхтар) і знак ліхтаря не входять у GPL: форк має називатися інакше й мати
власну іконку.

# Сторонні матеріали

- `feature/cinema/src/main/res/drawable-nodpi/ua_feed_hero.webp` — «Luxury Movie Theater Seats»,
  автор Author0612, [Wikimedia Commons](https://commons.wikimedia.org/wiki/File:Luxury_Movie_Theater_Seats.jpg),
  ліцензія [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/). Зменшено до 1920 px і
  перекодовано у WebP.

- `feature/cinema/src/main/res/drawable-nodpi/channel_*.png` — знаки сервісів і каналів: PNG-рендери SVG з
  [Wikimedia Commons](https://commons.wikimedia.org), ширина 960 px: `Netflix_2015_logo.svg`, `Disney+_logo.svg`,
  `HBO_logo.svg`, `Apple_TV_Plus_Logo.svg`, `Prime Video logo (2024).svg`, `Paramount+ logo.svg`,
  `Megogo logo.svg`, `Sweet.tv logo.svg`, `YouTube dark logo 2017.svg`, `1plus1 (2020, without slogan).svg`,
  `STB logo 2020.svg`, `Novyi kanal logo.svg`, `Discovery Channel - Logo 2019.svg`,
  `National Geographic Channel.svg`, `Logo Nat Geo Wild.svg`, `2018 Animal Planet logo.svg`,
  `BBC logo (1997-2021).svg`, `History Logo (White).svg`, `TLC Logo.svg`, `Suspilne logo.svg`. У знаках
  National Geographic, Nat Geo Wild, Animal Planet, MEGOGO й «Суспільне» чорний і сірий текст перефарбовано
  в білий для темного тла. Це торговельні марки їхніх власників; у Ліхтарі лише позначають сервіс чи канал
  і не означають партнерства.

- `core/adb/src/main/java/com/likhtar/home/core/adb/LocalAdb.kt` — клієнт ADB, перенесений на Kotlin
  з [Free My TV](https://github.com/simbasjungles/free-my-tv) (`app/src/io/freemytv/Adb.java`),
  ліцензія [MIT](feature/settings/src/main/assets/licenses/mit-free-my-tv.txt). Звідти ж порядок
  заміни домашнього екрана в `HomeTakeover.kt` (спершу `setupwraith`, потім лаунчер; перевірка Wi-Fi).
