#!/bin/zsh
# Draws every picture and turns it into new/art/<game>/<name>.webp. Run it in a copy of this folder, outside the project.
cd "${0:A:h}"; python3 build.py zoo masjid hajj water ramadan backs || exit 1
a=()
for f in new/svg/*/*.svg; do n=${${f#new/svg/}%.svg}; mkdir -p tmp/${n%/*} new/art/${n%/*}
  case $n in *_back_*) W=600 H=800;; *name_card*) W=600 H=240;; *) W=512 H=512;; esac
  echo "<body style='margin:0;background:transparent'><img src='$PWD/$f' width=$W height=$H style='display:block'>" > tmp/$n.html
  t=",t"; [[ $n == match/* ]] && t=""; a+=("tmp/$n.html,tmp/$n.png,$W,$H$t"); done
node page.mjs $a
for f in tmp/*/*.png; do n=${${f#tmp/}%.png}; x=(); [[ $n == match/* ]] && x=(-noalpha); cwebp -quiet -q 90 $x $f -o new/art/$n.webp; done
