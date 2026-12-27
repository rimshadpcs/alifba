# export.sh name... : new/svg/name.svg -> new/art/name.webp (new/scenes/ for the room) at its own size
J=(); for f in "$@"; do read w h < <(python3 -c "import json;print(*json.load(open('size.json'))['$f'])"); t=,t; case $f in room|colour_scene) t=;; esac
echo "<body style='margin:0;background:transparent'><img src='$PWD/new/svg/$f.svg' style='display:block;width:${w}px;height:${h}px'>" > png/$f.html; J+=("png/$f.html,png/$f.png,$w,$h$t"); done
node page.mjs "${J[@]}"; mkdir -p new/art new/scenes; for f in "$@"; do case $f in room) cwebp -quiet -q 90 -noalpha png/$f.png -o new/scenes/$f.webp;; colour_scene) cwebp -quiet -q 90 -noalpha png/$f.png -o new/art/$f.webp;; *) cwebp -quiet -q 90 png/$f.png -o new/art/$f.webp;; esac; done
