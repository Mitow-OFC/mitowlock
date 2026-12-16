// node tools/import-score.cjs Placar_Estadio.bbmodel
const fs=require('node:fs'),path=require('node:path');
const base=path.join(__dirname,'../src/main/resources/assets/mitowlock');
const board=JSON.parse(fs.readFileSync(process.argv[2],'utf8'));
const points=[],faces=[];
for(const e of board.elements){
 if(e.type!=='mesh'||e.rotation.some(Boolean))throw Error(e.name);
 const index=new Map();
 for(const [id,p] of Object.entries(e.vertices)){
  index.set(id,points.length);
  points.push(p.map((n,k)=>(n+e.origin[k])/16));
 }
 for(const f of Object.values(e.faces)){
  if(f.vertices.length!==4)throw Error('Expected quad');
  const t=board.textures[f.texture];
  faces.push({layer:f.texture,index:f.vertices.map(id=>index.get(id)),
   uv:f.vertices.flatMap(id=>f.uv[id].map((v,k)=>Math.round(65535*v/(k?t.height:t.width))))});
 }
}
faces.sort((a,b)=>a.layer-b.layer);
const b=Buffer.alloc(12+13*points.length+24*faces.length);
let n=0;
for(const x of [points.length,faces.length,faces.findIndex(f=>f.layer===1)])n=b.writeUInt32BE(x,n);
for(const p of points){
 n=b.writeUInt8(0,n);
 for(const x of p)n=b.writeFloatBE(x,n);
}
for(const f of faces)for(const v of f.index.concat(f.uv))n=b.writeUInt16BE(v,n);
fs.writeFileSync(path.join(base,'models/block/scoreboard.mesh'),b);
fs.mkdirSync(path.join(base,'textures/scenery'),{recursive:true});
board.textures.forEach((t,i)=>fs.writeFileSync(path.join(base,'textures/'+(i?'scenery/score_screen':'block/scoreboard')+'.png'),Buffer.from(t.source.split(',')[1],'base64')));
console.log(points.length,faces.length,n);
