# Makes the Seerah's pictures again, in a new folder outside the project: zsh build.sh /path/to/new/folder
set -e
H=${0:a:h}; W=${1:?a new folder}; mkdir -p $W; cp $H/../../prophets/scenes/redraw/*.py $H/../../prophets/scenes/redraw/page.mjs $H/seer.py $H/seesp.py $W/
cp -RL $H/../../prophets/scenes/redraw/lib $W/lib; mkdir -p $W/stick; cp $H/../../prophets/stickers/redraw/*.py $W/stick/
sed -i '' "s#/../stick/stickers.py#/stick/stickers.py#" $W/art0.py
cd $W; mkdir -p svg png view out sp
python3 -B go.py seer; python3 -B seesp.py
a=(); for n in valley night desert mountain green oasis plain; do for k in sky far front; do
  echo "<body style='margin:0;background:transparent'><img src='../svg/${n}_$k.svg' style='display:block'>" > view/x_${n}_$k.html
  a+=("view/x_${n}_$k.html,png/${n}_$k.png,2520,1480,t"); done; done
node page.mjs $a; node page.mjs $(cat sp/list); /usr/bin/python3 crop.py 0 7
