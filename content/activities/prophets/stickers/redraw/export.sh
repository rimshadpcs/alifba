#!/bin/zsh
# Draws the 25 stickers into out/ as 384 x 384 PNGs. Run it in a copy of this folder, outside the project.
cd "${0:A:h}"; mkdir -p new/svg; python3 build.py stickers || exit 1; mkdir -p tmp out; a=()
for f in new/svg/prophets/*.svg; do n=${${f:t}%.svg}; echo "<body style='margin:0;background:transparent'><img src='$PWD/$f' width=384 height=384 style='display:block'>" > tmp/$n.html; a+=("tmp/$n.html,tmp/$n.png,384,384,t"); done
node page.mjs $a; for p in tmp/*.png; do pngquant --quality=88-100 --speed 1 --strip --force -o out/${p:t} $p; done
