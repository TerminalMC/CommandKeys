# Changelog

## 3.104.3-beta.1

- Added an experimental API for add-ons (enderger) (#53)
- Fixed a bug causing HOLD and RELEASE mode macros to respond to release of the primary keybind only
- Fixed a bug causing CYCLE mode macros to start from index 1 rather than 0 when stepping forward

## 3.104.2

- Fixed reversal of `addToHistory` and `showHudMessage` options on normal send (BarrierFly) (#52)
- Fixed text selection using chained clicks and click-drag
- Fixed an issue causing the game to freeze when using multiple coordinate offset placeholders for
  the same axis

## 3.104.1

- Added a filter for invalid characters before sending text

## 3.104.0

- Updated to mc26.3

## 3.104.0-beta.1

- Updated to mc26.3-rc-2

## 3.103.1

- Fixed an invalid mixin configuration on NeoForge

## 3.103.0

- Updated to mc26.2

## 3.3.0-beta.1

- Updated to mc26.2-pre.2
- Mod versioning scheme now resets `minor` on increment of either `major` or `mc`
