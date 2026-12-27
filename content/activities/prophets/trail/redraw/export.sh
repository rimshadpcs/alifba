#!/bin/zsh
# Draws the Prophets' trail's pictures into out/ as trail_{name}.png. Run it in a copy of content/activities/prophets, outside the project (it also reads stickers/redraw).
cd "${0:A:h}"; rm -rf svg tmp out; mkdir -p svg tmp out new/svg; python3 -B export.py || exit 1
node page.mjs $(cat tmp/list) || exit 1; for p in tmp/*.png; do pngquant --quality=88-100 --speed 1 --strip --force -o out/trail_${p:t} $p || cp $p out/trail_${p:t}; done; ls out | wc -l; du -sh out
