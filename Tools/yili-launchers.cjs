// Run from the repository root with node Tools/yili-launchers.cjs after generateAppIcons.
// Android vector layers share YiliGram's tabby silhouette and preserve each artist's background.
const fs = require('node:fs');
const root = 'TMessagesProj/src/main/';
const reg = root + 'java/com/exteragram/messenger/appicons/GeneratedAppIcons.java';
let registry = fs.readFileSync(reg, 'utf8');
const colors = {
    winter: 'fffdf9 ffb8b9 8c2437', orbit:'ffffff b9c6d9 161622', editor:'ffffff fdfdfd 111017',
    mole:'f6f0eb b1a39e 493836', echpochmak:'ffd692 bb6a23 793919', avatar:'ffe2a8 e8965d 922718',
    candy:'fffc76 ff7217 401419', guitar:'ffe9d0 ffd6ac 402310', sus:'ff4334 b90015 31071a',
    frog:'bae659 577514 213410', hamster:'ffffff d3d0d5 342b3c', sponge:'fff183 f8b92e a86409',
    invincible:'fff04a ffd500 891717', flappy:'ffe758 ff8d1c 301c18', nyan_cat:'ffd0eb ff77b9 342641',
    ice_age:'f2ffff 7bc3ed 174d80', fish:'a8def5 5aabcb 2f507e', psychosis:'90b0db 6988bc 203863',
    xp:'63a0ff 1941b7 ffffff', nasa:'ffffff d3ddff 112964', cyberpunk:'151823 080914 fff500',
    space:'ffffff ccc9fc 38366a', jellyfish:'f6d5ff 8663d2 312452', human:'fffde2 fff9bf 1614c7',
    sunset:'563959 1e1426 fbc8e3', amethyst:'8192ff fb77da 492058', aurora:'ffffff fff2fa b32862',
    osu:'ff9bce de2371 ffffff', google:'689aff 0047bf ffffff', google26:'99baff 0070ee ffffff',
};
const ns = 'xmlns:android="http://schemas.android.com/apk/res/android"';
const face = 'M34,45 Q29,25 36,31 L44,37 Q54,34 64,37 L72,31 Q79,25 74,45 C85,64 78,77 54,77 C30,77 23,64 34,45Z';
const ink = 'M35,35L41,40L36,44Z M73,35L67,40L72,44Z M52,37Q54,47 56,37Z M47,38Q48,44 51,45L49,38Z M61,38Q60,44 57,45L59,38Z M36,48Q41,44 46,49Q41,47 36,48Z M72,48Q67,44 62,49Q67,47 72,48Z M50.8,57.4Q54,55.8 57.2,57.4Q56,59.8 54,61Q52,59.8 50.8,57.4Z M54,59Q54,62.4 49,65Q53,60 54,61Q55,60 59,65Q54,62.4 54,59Z';
const path = (d, fill, extra = '') => '    <path android:pathData="' + d + '" android:fillColor="#' + fill + '" ' + extra + '/>\n';
const stroke = (d, color, size) => path(d, '00000000', 'android:strokeColor="#' + color + '" android:strokeWidth="' + size + '" android:strokeLineJoin="round"');
const star = (x,y,r) => path('M'+x+','+y+'m0,-'+r+'q0,'+r+' '+r+','+r+'q-'+r+',0 -'+r+','+r+'q0,-'+r+' -'+r+',-'+r+'q'+r+',0 '+r+',-'+r+'Z','ffffff');
const xml = '<?xml version="1.0" encoding="utf-8"?>\n';
const put = (dir,name,body) => {
    fs.mkdirSync(root+dir,{recursive:true});
    fs.writeFileSync(root+dir+'/'+name+'.xml',xml+body);
};
const vector = body => '<vector '+ns+' xmlns:aapt="http://schemas.android.com/aapt" android:width="108dp" android:height="108dp" android:viewportWidth="108" android:viewportHeight="108">\n'+body+'</vector>\n';
function layer(id) {
    const [a,b,c] = colors[id].split(' ');
    let out = '';
    if (id === 'orbit') out += path('M35,48L0,58V108H44L68,72Z','08080c')+star(27,65,3)+star(40,81,3);
    if (id === 'editor') out += path('M0,32H75V108H0Z','ff4138')+stroke('M0,32H75V108','00baff',1)+path('M72,29h6v6h-6Z','ffffff','android:strokeColor="#00baff" android:strokeWidth="1"');
    if (id === 'nyan_cat') ['f8495b','ffac39','fced56','62d785','62cafd','ac6de5'].forEach((col,i)=>out+=path('M0,'+(79+3*i)+'l43,-28v3L0,'+(82+3*i)+'Z',col));
    if (['space','cyberpunk','sunset','ice_age','jellyfish'].includes(id)) {
        for(let i=8;i>0;i--) out+=stroke(face,'12'+(id==='space'?'829fff':id==='sunset'?'311a3d':id==='cyberpunk'?c:a),i*1.25);
    }
    const edge = ['editor','cyberpunk','osu','candy','sus','xp','guitar'].includes(id);
    out+='    <path android:pathData="'+face+'" android:strokeLineJoin="round" android:strokeColor="#'+(edge?c:'77'+a)+'" android:strokeWidth="'+(edge?2.1:0.65)+'">\n'+
         '        <aapt:attr name="android:fillColor">\n            <gradient android:startX="42" android:startY="34" android:endX="66" android:endY="76" android:startColor="#'+a+'" android:endColor="#'+b+'"/>\n        </aapt:attr>\n    </path>\n';
    out+='    <group>\n    <clip-path android:pathData="'+face+'"/>\n';
    if (['amethyst','osu','ice_age','frog'].includes(id)) out+=path('M28,43L55,35L49,66Z M49,66L77,43L63,78Z M28,43L49,66L30,74Z','33ffffff')+stroke('M28,43L49,66L55,35L77,43L49,66L63,78','44ffffff',0.45);
    if (id==='xp') out+=path('M26,35L52,55L72,30Z','ff7830')+path('M54,56L77,32L83,72Z','6fca19')+path('M32,75L53,57L78,78Z','ffcc1a');
    if (id==='google') out+=path('M25,52L53,55L62,28H26Z','e94335')+path('M25,52L54,55L48,80H23Z','fbbc05')+path('M48,80L54,55L84,69V80Z','34a853');
    if (id==='invincible') out+=path('M25,73L89,15L50,56L83,39L50,69L63,52Z','ccbd1326');
    if (id==='sponge') out+=path('M36,61a3,3 0,1 0,6,0a3,3 0,1 0,-6,0 M59,70a2,2 0,1 0,4,0a2,2 0,1 0,-4,0','66c87c13');
    out+=path('M24,70Q54,79 84,70V82H24Z','1c000000')+'</group>\n';
    if(edge) out+=stroke(face,c,1.8);
    out+=path(ink,c);
    const eye = c==='ffffff' ? '172143' : c;
    for(const x of [42.5,65.5]) {
        const circle = (cx,cy,r) => 'M'+(cx-r)+','+cy+'a'+r+','+r+' 0,1 0,'+(2*r)+',0a'+r+','+r+' 0,1 0,-'+(2*r)+',0Z';
        out+=path(circle(x,52.4,4.35),'ffffff','android:strokeColor="#'+eye+'" android:strokeWidth="1.15"');
        out+=path(circle(x+(x<54?0.65:-0.65),52.5,3.05),eye)+path(circle(x-0.45,51.25,0.96),'ffffff');
    }
    if (id==='nasa') out+=stroke('M14,82Q54,62 98,30','ff4d21',2.2);
    if (id==='ice_age') out+=path('M38,72l2,8l1,-7l2,2l1,8l2,-9Z','a1dfff');
    if (id==='winter') out+=star(27,48,3)+star(79,35,3.8)+star(73,75,2.4);
    if (id==='candy'||id==='fish') out+=path('M31,56Q34,43 43,43Q36,46 31,56Z','aaffffff');
    if (id==='sus') out+=path('M57,47H71Q78,47 78,53Q78,59 71,59H57Q52,59 52,53Q52,47 57,47Z','82c4db','android:strokeColor="#31071a" android:strokeWidth="2"')+stroke('M57,50H67','ffffff',1.8);
    return vector(out);
}

for(const id of [...Object.keys(colors),'monet']) {
    const name = 'ic_launcher_'+id;
    const icon = 'yili_cat_'+id;
    const dir = 'res-appicons/mipmap-anydpi-v26';
    const src = fs.readFileSync(root+dir+'/'+name+'.xml','utf8');
    const bg = src.match(/<background android:drawable="([^"]+)"/)[1];
    let mono = '    <monochrome android:drawable="@drawable/ic_launcher_monochrome" />\n';
    if(id==='monet') {
        const original = fs.readFileSync(root+'res/drawable/ic_launcher_monochrome.xml','utf8');
        put('res/drawable-v31',icon,original.slice(original.indexOf('<vector')).replace('#FFFFFFFF','@color/ic_foreground_monet'));
    } else {
        put('res/drawable',icon,layer(id));
        put('res/mipmap-anydpi-v24',name,'<layer-list '+ns+'>\n    <item android:drawable="'+bg+'"/>\n    <item android:drawable="@drawable/'+icon+'" android:left="-8dp" android:top="-8dp" android:right="-8dp" android:bottom="-8dp"/>\n</layer-list>\n');
    }
    put(dir,name,'<adaptive-icon '+ns+'>\n    <background android:drawable="'+bg+'" />\n    <foreground android:drawable="@drawable/'+icon+'" />\n'+mono+'</adaptive-icon>\n');
    registry = registry.split('\n').map(line=>line.includes('AppIcon.of("'+id+'",') ?
        line.replace(/, (true|false), R\.[^,]+, [^)]+\)/,', $1, R.drawable.'+icon+', R.drawable.ic_launcher_monochrome)').replace('"exteraGram"', '"YiliGram"') : line).join('\n');
    if(!registry.includes('R.drawable.'+icon+',')) throw new Error(id);
}
fs.writeFileSync(reg,registry);
