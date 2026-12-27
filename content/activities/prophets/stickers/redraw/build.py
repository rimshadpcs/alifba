import sys,importlib,json,os
for m in sys.argv[1:]:
    M=importlib.import_module(m)
    for n,s in M.C.items():
        W,H=(600,800) if '_back_' in n else (600,240) if 'name_card' in n else (512,512); os.makedirs('new/svg/'+n.split('/')[0],exist_ok=True); open(f'new/svg/{n}.svg','w').write(f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 {W} {H}" width="{W}" height="{H}">{s}</svg>')
b='<body style="margin:0;background:#FFF8EA;width:1500px">'+''.join(f'<img src="new/svg/{n}.svg" style="width:290px;height:290px;object-fit:contain;margin:4px">' for m in sys.argv[1:] for n in importlib.import_module(m).C)
open('p.html','w').write(b)
