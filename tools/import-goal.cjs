// node tools/import-goal.cjs <file.bbmodel> (Blockbench 5 mesh, 16 units/block)
const fs=require('fs'), path=require('path');
const src=JSON.parse(fs.readFileSync(process.argv[2],"utf8"));
const assets=path.join(__dirname,"../src/main/resources/assets/mitowlock");
if(src.elements.length!==22 || src.groups.some(g=>g.rotation.some(Boolean))) throw Error("Unexpected goal rig");
const points=[], faces=[];
for(const [i,e] of src.elements.entries()){
 if(e.type!=="mesh"||e.rotation.some(Boolean)||e.origin.some(Boolean)) throw Error(e.name);
 // Preserve the original frame. A triangular cross-section is sufficient for the
 // two thin cables and four sides suffice for the reinforced edge of the net.
 if (i>=8 && i<=15) continue;
 if ((i>=5 && i<=7) || i===18 || i===21) {
  const rim=i<=7, stride=rim?8:6, count=stride/2;
  const rings=Object.keys(e.vertices).length/stride;
  const uv=rim?[49,1,63,1,63,31,49,31]:[1,33,15,33,15,63,1,63];
  for(let j=0;j<rings;j++){
   // Elements 6 and 7 contain two separate tubes. Don't bridge the top
   // hem to the bottom of the corner. Give the vertical hem the same
   // subdivisions as its adjacent panels so it bends with them.
   const corner=(i===6||i===7)&&j>=18;
   if(corner && j===19) continue;
   const first=points.length;
   for(let step=0;step<=(corner?8:0);step++)for(let k=0;k<count;k++){
    const p=e.vertices[(j*stride+k*2).toString(16).padStart(4,'0')];
    const to=corner?e.vertices[((j+1)*stride+k*2).toString(16).padStart(4,'0')]:p;
    points.push([+rim,...p.map((x,t)=>(x+(to[t]-x)*step/8)/16)]);
    if(corner?step>0:j>0){
     const a=first+step*count+k, b=first+step*count+(k+1)%count;
     faces.push([a-count,b-count,b,a,...uv]);
    }
   }
  }
  continue;
 }
 const ids=new Map();
 for(const face of Object.values(e.faces)){
  if(face.texture!==0||face.vertices.length!==4)throw Error(e.name);
  const idx=face.vertices.map(key=>{
   if(!ids.has(key)){ids.set(key,points.length);points.push([0,...e.vertices[key].map(x=>x/16)]);}
   return ids.get(key);
  });
  faces.push([...idx,...face.vertices.flatMap(key=>face.uv[key])]);
 }
}

// Retain the original line counts and sag. Each patch covers several squares,
// sharing vertices with its neighbours (including across the panel seams).
const firstPanel=faces.length, knots=new Map();
function panel(cols,rows,width,roof,surface){
 const index=[];
 for(let j=0;j<=rows;j++){
  for(let i=0;i<=cols;i++){
   const u=i/cols, v=j/rows, xyz=surface(u,v);
   const key=xyz.map(x=>Math.round(x*1e5)).join(',');
   if(!knots.has(key)){knots.set(key,points.length);points.push([1,...xyz]);}
   const n=index.length;
   index.push([knots.get(key), (1+u*width*22)/16, (1+24*(roof?17*v:.57+12.44*v))/8]);
   if(i&&j){
    const quad=[index[n-cols-2],index[n-cols-1],index[n],index[n-1]];
    faces.push([...quad.map(q=>q[0]),...quad.flatMap(q=>q.slice(1))]);
   }
  }
 }
}
const roofY=(q,t)=>5.892+(.44*q-.555)*t-(1.73+.13*q)*t*(1-t);
panel(22,8,42,true,(u,v)=>{
 const x=2*u-1,q=x*x;
 return [7.55*x,roofY(q,v),v*(5.71+.29*q)];
});
panel(22,8,44,false,(u,v)=>{
 const x=2*u-1,q=x*x;
 return [7.55*x,v*roofY(q,1),6+(1-q)*(.125*v-.415*v*v)];
});
for(const side of [-1,1])panel(8,8,13,false,(u,v)=>[
 side*(7.55+.055*Math.sin(Math.PI*u)*Math.sin(Math.PI*v)),v*roofY(1,u),6*u
]);

// Only the front and the lower hem may have free edges.
const uses=new Map();
for(const face of faces.slice(firstPanel))for(let j=0;j<4;j++){
 const id=[face[j],face[(j+1)%4]].sort().join(':');
 uses.set(id,(uses.get(id)||0)+1);
}
if([...uses.values()].filter(n=>n===1).length!==2*22+4*8||Math.max(...uses.values())>2)
 throw Error('Open net seam');

// Alpha cutout, two pixels per strand. Keep clear margins so there is no
// dependency on texture wrap mode or sampling outside the PNG.
const zlib=require('node:zlib');
function u32(x){const b=Buffer.alloc(4);b.writeUInt32BE(x);return b;}
function chunk(type,data){
 const body=Buffer.concat([Buffer.from(type),data]);
 return Buffer.concat([u32(data.length),body,u32(zlib.crc32(body))]);
}
function png(name,w,h,pixel){
 const raw=Buffer.alloc((w*4+1)*h);
 for(let y=0;y<h;y++)for(let x=0;x<w;x++)
  raw.writeUInt32BE(pixel(x,y)>>>0,y*(w*4+1)+1+4*x);
 const hdr=Buffer.concat([u32(w),u32(h),Buffer.from([8,6,0,0,0])]);
 fs.writeFileSync(path.join(assets,'textures/block/'+name+'.png'),Buffer.concat([
  Buffer.from('89504e470d0a1a0a','hex'),chunk('IHDR',hdr),chunk('IDAT',zlib.deflateSync(raw)),chunk('IEND',Buffer.alloc(0))]));
}
png('goal_net',1024,512,(x,y)=>x%22<2||y%24<2?0xd6e8ffff:0xd6e8ff00);
png('goal_net_mini',64,64,(x,y)=>x%8<2||y%16<3?0xc0d8efff:0xc0d8ef00);

// Baked inventory/hand model. No per-frame calls to the world renderer.
const miniature={parent:"minecraft:block/block",textures:{particle:"mitowlock:block/stadium_goal",
 frame:"mitowlock:block/stadium_goal",net:"mitowlock:block/goal_net_mini"},elements:[],
 display:{gui:{rotation:[20,152,0],translation:[0,0,0],scale:[.93,.93,.93]}}};
function part(from,to,sides=['north','south','east','west','up','down'],uv){
 const faces={};
 for(let side of sides)faces[side]={uv:uv||[1,1,3,6],texture:uv?'#net':'#frame'};
 miniature.elements.push({from,to,faces});
}
part([0,11,4],[16,11.8,4.8]);
for(let x of [0,15.2]){
 part([x,4,4],[x+.8,11,4.8]);
 part([x,4,4.8],[x+.8,4.5,10.5]);
 part([x+.4,4,4.6],[x+.4,11.2,10.5],['east','west'],[0,0,8,16]);
}
part([.4,4,10.5],[15.6,11.2,10.5],['north','south'],[0,0,16,16]);
part([.4,11.2,4.6],[15.6,11.2,10.5],['up','down'],[0,0,16,16]);
fs.writeFileSync(path.join(assets,'models/item/stadium_goal.json'),JSON.stringify(miniature,null,2)+'\n');
if(points.length>65535)throw Error('Goal mesh exceeds the index range');
const bytes=Buffer.alloc(12+points.length*13+faces.length*24);
let n=0;for(const value of [points.length,faces.length,firstPanel])n=bytes.writeUInt32BE(value,n);
for(let [flag,...p] of points){n=bytes.writeUInt8(flag,n);for(let v of p)n=bytes.writeFloatBE(v,n);}
for(let f of faces)for(let [j,v] of f.entries())n=bytes.writeUInt16BE(j<4?v:Math.round(v*1024),n);
fs.writeFileSync(path.join(assets,'models/block/stadium_goal.mesh'),bytes);
fs.writeFileSync(path.join(assets,'textures/block/stadium_goal.png'),Buffer.from(src.textures[0].source.split(',')[1],'base64'));
console.log(points.length,faces.length,firstPanel,n);
