# export.sh name ... : SVGs to WebP at the old sizes
mkdir -p png; J=()
for f in "$@"; do d=$(ffprobe -v error -show_entries stream=width,height -of csv=p=0 now/art/$f.webp); w=${d%,*}; h=${d#*,}
 t=",t"; case $f in room|globe_lights|timeline_path) t="";; esac
 echo "<body style='margin:0;background:transparent'><img src='$PWD/new/svg/$f.svg' style='display:block;width:${w}px;height:${h}px'></body>" > png/$f.html; J+=("png/$f.html,png/$f.png,$w,$h$t"); done
node page.mjs "${J[@]}"
for f in "$@"; do case $f in room|globe_lights|timeline_path) cwebp -quiet -q 92 -noalpha png/$f.png -o new/$f.webp;; *) cwebp -quiet -q 90 png/$f.png -o new/$f.webp;; esac; done
