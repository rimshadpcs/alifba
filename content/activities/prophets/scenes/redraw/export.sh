mkdir -p png out; J=(); for f in svg/*.svg; do n=$(basename $f .svg); J+=("$f,png/$n.png,2520,1480,t"); done
node page.mjs $J[1,25] & sleep 1; node page.mjs $J[26,50] & sleep 1; node page.mjs $J[51,75] & wait; ls png | wc -l
