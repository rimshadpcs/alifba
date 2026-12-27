# go.py ch1 [names]: writes the layers, draws them and puts the app's own track over them
import sys,importlib,os
os.makedirs('new/svg',exist_ok=True) # the shared shapes' files write themselves here; not needed afterwards
from land import *
m=importlib.import_module(sys.argv[1]); names=sys.argv[2:] or list(m.S); os.makedirs('view',exist_ok=True); L=[]
for n in names:
    b,fr=m.S[n](); write(n,b,fr)
    open(f'view/{n}.html','w').write(f"<body style='margin:0;overflow:hidden;background:#fff'><div style='position:relative;width:1920px;height:1080px;overflow:hidden'>"+''.join(f"<img src='../svg/{n}_{k}.svg' style='position:absolute;left:-600px;top:-200px'>" for k in ('sky','far','front'))+f"<img src='../way/{n}.png' style='position:absolute;left:0;top:0'></div>"); L.append(f'view/{n}.html,view/{n}.png,1920,1080')
open('view/list','w').write('\n'.join(L))
