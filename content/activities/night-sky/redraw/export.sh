# export.sh name... : new/svg/name.svg -> new/name.webp at its own size (see-through but for the two scenes)
J=(); for f in "$@"; do read w h < <(python3 -c "import json;print(*json.load(open('size.json'))['$f'])"); t=,t; case $f in night-panorama|finale_desert) t=;; esac
echo "<body style='margin:0;background:transparent'><img src='$PWD/new/svg/$f.svg' style='display:block;width:${w}px;height:${h}px'>" > png/$f.html; J+=("png/$f.html,png/$f.png,$w,$h$t"); done
node page.mjs "${J[@]}"; for f in "$@"; do case $f in night-panorama) mkdir -p new/scenes; cwebp -quiet -q 90 -noalpha png/$f.png -o new/scenes/$f.webp;; finale_desert) cwebp -quiet -q 90 -noalpha png/$f.png -o new/$f.webp;; *) cwebp -quiet -q 90 png/$f.png -o new/$f.webp;; esac; done
