# the loose parts of the eight moving pieces, each on a 512 x 512 card; the apps put them together (drawToyPictures)
from base import *
import animals as a, objects as o, places as p, stages
X=o.X; s=open('lib/quran-zoo/zoo_trough.svg').read(); s=s[s.index('>')+1:s.rindex('</svg>')]
i=s.index('<ellipse cx="256" cy="244" rx="186"'); j=s.index('<rect x="150" y="262"')
IN='M70 244 a186 27 0 1 0 372 0 a186 27 0 1 0 -372 0 Z'
half=clip(IN,el(256,263,186,27,'#5E9FDB')+el(262,269,160,18,'#8FCBF0'))
P={'scales_stand':o.stand(),'scales_hub':o.hub,'scales_beam':X['scales_beam'],'scales_pan':X['scales_pan'],'scales_pan_goods':X['scales_pan_goods'],
 'armour_done':X['armour_done'],'trough':stages.trough(0),'trough_half':half+s[j:],'trough_full':s[i:j]+s[j:],
 'storehouse_open':X['storehouse_open'],'grain':o.grain(1).split('>',2)[2] if 0 else None,'cup_empty':o.cup(0),
 'cup_stream':ln('M176 190 Q300 120 372 300','#57AEE6',20)+ln('M180 186 Q300 124 370 290','#D3EEFC',6)+''.join(ci(x,y,6,'#57AEE6') for x,y in ((350,300),(396,296),(372,276))),
 'kaaba_done':X['kaaba_done'],**{f'kaaba_{n}':o.kstage(n) for n in range(1,9)}}
_c=o.clip; o.clip=lambda d,x:x; P['grain']=o.grain(1); o.clip=_c   # the apps cut the grain to the doorway themselves
