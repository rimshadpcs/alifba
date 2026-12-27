// page.mjs file.html out.png w h [transparent]  : picture of a page with Chrome
import{spawn}from'node:child_process';import{writeFileSync,mkdtempSync}from'node:fs';import{tmpdir}from'node:os';import{join,resolve}from'node:path';
const jobs=process.argv.slice(2).map(a=>a.split(',')); // html,out,w,h[,t]
const port=9500+Math.floor(process.pid%400);
const ch=spawn('/Applications/Google Chrome.app/Contents/MacOS/Google Chrome',['--headless=new','--disable-gpu','--allow-file-access-from-files','--remote-debugging-port='+port,'--user-data-dir='+mkdtempSync(join(tmpdir(),'pg-')),'about:blank'],{stdio:'ignore'});
setTimeout(()=>{console.log('gave up');ch.kill();process.exit(1)},90000).unref();
const sl=ms=>new Promise(r=>setTimeout(r,ms));let t;for(let i=0;i<150&&!t;i++){await sl(200);try{t=(await(await fetch(`http://127.0.0.1:${port}/json`)).json()).find(x=>x.type==='page')}catch{}}
const ws=new WebSocket(t.webSocketDebuggerUrl);await new Promise(r=>ws.onopen=r);let id=0;const w=new Map();let load;ws.onmessage=m=>{const d=JSON.parse(m.data);if(d.id)w.get(d.id)(d);if(d.method==='Page.loadEventFired')load?.()};
const cmd=(method,params={})=>new Promise(r=>{w.set(++id,r);ws.send(JSON.stringify({id,method,params}))});await cmd('Page.enable');
for(const [f,o,W,H,tr] of jobs){await cmd('Emulation.setDeviceMetricsOverride',{width:+W,height:+H,deviceScaleFactor:1,mobile:false});await cmd('Emulation.setDefaultBackgroundColorOverride',tr?{color:{r:0,g:0,b:0,a:0}}:{});
 const p=new Promise(r=>load=r);await cmd('Page.navigate',{url:'file://'+resolve(f)});await p;await sl(150);const r=await cmd('Page.captureScreenshot',{format:'png',clip:{x:0,y:0,width:+W,height:+H,scale:1}});writeFileSync(o,Buffer.from(r.result.data,'base64'))}
ws.close();ch.kill();process.exit(0);
