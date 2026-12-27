# export.sh name... : new/svg/name.svg -> new/art/name.webp (new/scenes/ for the street) at its own size
J=(); for f in "$@"; do read w h < <(python3 -c "import json;print(*json.load(open('size.json'))['$f'])"); t=,t; case $f in city|city_map|world_map) t=;; esac
echo "<body style='margin:0;background:transparent'><img src='$PWD/new/svg/$f.svg' style='display:block;width:${w}px;height:${h}px'>" > png/$f.html; J+=("png/$f.html,png/$f.png,$w,$h$t"); done
node page.mjs "${J[@]}"; for f in "$@"; do case $f in city) cwebp -quiet -q 90 -noalpha png/$f.png -o new/scenes/$f.webp;; city_map|world_map) cwebp -quiet -q 90 -noalpha png/$f.png -o new/art/$f.webp;; *) cwebp -quiet -q 90 png/$f.png -o new/art/$f.webp;; esac; done
