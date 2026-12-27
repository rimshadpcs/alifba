import{spawn}from'node:child_process';import{writeFileSync,mkdtempSync}from'node:fs';import{tmpdir}from'node:os';import{join}from'node:path';
const D='/Users/rimshad/Documents/iosApp/garden-mock';
const ch=spawn('/Applications/Google Chrome.app/Contents/MacOS/Google Chrome',['--headless=new','--disable-gpu','--remote-debugging-port=9477','--user-data-dir='+mkdtempSync(join(tmpdir(),'rumi-')),'about:blank'],{stdio:'ignore'});
const end=setTimeout(()=>{console.log('gave up');ch.kill();process.exit(1)},80000);
const sl=ms=>new Promise(r=>setTimeout(r,ms));let t;for(let i=0;i<120&&!t;i++){await sl(250);try{t=(await(await fetch('http://127.0.0.1:9477/json')).json()).find(x=>x.type==='page')}catch{}}
const ws=new WebSocket(t.webSocketDebuggerUrl);await new Promise(r=>ws.onopen=r);let id=0;const w=new Map();ws.onmessage=m=>{const d=JSON.parse(m.data);if(d.id)w.get(d.id)(d)};
const cmd=(method,params={})=>new Promise(r=>{w.set(++id,r);ws.send(JSON.stringify({id,method,params}))});
const js=async e=>{const r=await cmd('Runtime.evaluate',{expression:e,returnByValue:true});if(r.result?.exceptionDetails)throw Error(r.result.exceptionDetails.exception?.description);return r.result.result.value};
await cmd('Page.enable');await cmd('Page.navigate',{url:'file://'+D+'/garden.html'});
for(let i=0;i<120;i++){await sl(250);try{if(await js('typeof kitten==="function"'))break}catch{}}
// one scale for both, feet at 0.92 of the picture, middle of the picture, soft shadow like the other kitchen things
for(const [n,p] of [['kitchen_cat_awake','kitten(g,"sit",0,0)'],['kitchen_cat_sleep','kitten(g,"nap",0,0)']]){const u=await js(`(()=>{const S=1536,K=26,c=document.createElement('canvas');c.width=c.height=S*1.6;let g=c.getContext('2d');g.translate(S*.8,S*1.1);g.scale(K,K);${p};
 const d=g.getImageData(0,0,c.width,c.height).data;let x0=1e9,x1=0,y1=0,y0=1e9;for(let y=0;y<c.height;y+=1)for(let x=0;x<c.width;x+=1)if(d[(y*c.width+x)*4+3]>150){if(x<x0)x0=x;if(x>x1)x1=x;if(y>y1)y1=y;if(y<y0)y0=y}
 const o=document.createElement('canvas');o.width=o.height=S;g=o.getContext('2d');g.fillStyle='rgba(0,0,0,.12)';g.beginPath();g.ellipse(S/2,S*.905,(x1-x0)*.46,S*.03,0,0,7);g.fill();g.drawImage(c,S/2-(x0+x1)/2,S*.92-y1);window.info=[x1-x0,y1-y0].map(v=>(v/S).toFixed(3)).join(' x ');return o.toDataURL('image/png')})()`);console.log(n,await js('info'));writeFileSync(`rumi/${n}.big.png`,Buffer.from(u.split(',')[1],'base64'))}
clearTimeout(end);ws.close();ch.kill();
