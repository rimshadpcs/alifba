# draws the mini games' pieces into new/svg
import json,kit,pieces
z=json.load(open('size.json')); P=dict(pieces.C1)
try:
    import maps; P.update(maps.M)
except ImportError: pass
for n,(fn,w,h) in P.items(): kit.write(n,fn(),w,h); z[n]=(w,h)
json.dump(z,open('size.json','w'))
