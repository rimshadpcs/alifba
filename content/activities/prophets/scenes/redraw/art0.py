# the stickers' pictures without their gold ring
import re,os
_h=os.path.dirname(os.path.abspath(__file__))
src=open(next(p for p in (_h+'/../../stickers/redraw/stickers.py',_h+'/../stick/stickers.py') if os.path.exists(p))).read()
i=src.index('def st('); j=src.index('P=((112,176,13)')
ns={}
exec(src[:i]+"def st(art,*a,**k): return art\n"+src[j:],ns)
ART=ns['S']; N=ns
