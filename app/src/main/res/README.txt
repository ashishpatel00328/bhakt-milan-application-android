BhaktMilan exact-logo Android assets

These assets were generated directly from the supplied GoldenLotusCoupleEmblem.png.
They use the exact artwork, not a regenerated or approximated logo.

Copy/merge folders into app/src/main/res/:
- mipmap-mdpi/ic_launcher.png (48x48)
- mipmap-hdpi/ic_launcher.png (72x72)
- mipmap-xhdpi/ic_launcher.png (96x96)
- mipmap-xxhdpi/ic_launcher.png (144x144)
- mipmap-xxxhdpi/ic_launcher.png (192x192)
- mipmap-anydpi-v26/ic_launcher.xml
- drawable-nodpi/ic_launcher_background.png
- drawable-nodpi/ic_launcher_foreground.png (transparent)
- play_store_icon_512.png (Google Play listing asset; upload separately)

Manifest:
android:icon="@mipmap/ic_launcher"
android:roundIcon="@mipmap/ic_launcher"

Note:
The adaptive icon background layer contains the exact full artwork, while the
foreground layer is transparent. The launcher applies its device-specific mask.
Preview on target launchers before production release.
