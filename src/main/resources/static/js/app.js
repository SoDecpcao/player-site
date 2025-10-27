const $ = (s, el=document) => el.querySelector(s);
const tracksEl = $('#tracks');
const addBtn   = $('#addLink');
const linkIn   = $('#link');
const titleIn  = $('#title');
const artistIn = $('#artist');

const upForm   = $('#upForm');
const npCover  = $('#npCover');
const npTitle  = $('#npTitle');
const npArtist = $('#npArtist');
const npIframe = $('#npIframe');
const npAudio  = $('#npAudio');

async function api(path, opt={}){ const r=await fetch(path,opt); if(!r.ok) throw new Error(await r.text()); return r.json?.() ?? null; }

function card(t){
    const el = document.createElement('div');
    el.className = 'track';
    el.innerHTML = `
    <img class="cover" src="${t.coverUrl || '/img/mp3-cover.png'}" alt="">
    <div class="meta">
      <div class="title">${t.title || (t.source==='MP3'?'Faixa MP3':'Faixa')}</div>
      <div class="artist">${t.artist || t.source}</div>
      <div class="actions">
        <button class="play">▶ Reproduzir</button>
        <button class="del">Excluir</button>
      </div>
    </div>`;
    $('.play', el).addEventListener('click', ()=> play(t));
    $('.del', el).addEventListener('click', async ()=>{
        if(confirm('Excluir esta faixa?')){
            await fetch('/api/tracks/'+t.id, {method:'DELETE'});
            el.remove();
        }
    });
    return el;
}

function play(t){
    npCover.src   = t.coverUrl || '/img/mp3-cover.png';
    npTitle.textContent  = t.title || 'Faixa';
    npArtist.textContent = t.artist || t.source;

    // alterna player conforme a fonte
    if(t.source === 'MP3'){
        npIframe.style.display='none';
        npAudio.style.display='block';
        npAudio.src = t.embedUrl;
        npAudio.play().catch(()=>{});
    }else{
        npAudio.pause(); npAudio.style.display='none';
        npIframe.style.display='block';
        npIframe.src = t.embedUrl; // spotify/youtube embed
    }
    // scroll até o player em telas menores
    document.querySelector('.nowplaying').scrollIntoView({behavior:'smooth', block:'end'});
}

async function load(){
    const list = await api('/api/tracks');
    tracksEl.innerHTML='';
    list.forEach(t=> tracksEl.appendChild(card(t)));
}

addBtn?.addEventListener('click', async ()=>{
    const url = linkIn.value.trim(); if(!url) return linkIn.focus();
    try{
        const body = JSON.stringify({ url, title:titleIn.value.trim(), artist:artistIn.value.trim() });
        const t = await api('/api/tracks', { method:'POST', headers:{'Content-Type':'application/json'}, body });
        tracksEl.prepend(card(t));
        linkIn.value=''; titleIn.value=''; artistIn.value='';
    }catch(e){ alert(e.message || 'Erro ao adicionar link'); }
});

upForm?.addEventListener('submit', async (e)=>{
    e.preventDefault();
    const fd = new FormData(upForm);
    try{
        const r = await fetch('/api/upload', { method:'POST', body: fd });
        if(!r.ok) throw new Error(await r.text());
        const t = await r.json();
        tracksEl.prepend(card(t));
        upForm.reset();
    }catch(e){ alert(e.message || 'Falha no upload'); }
});

load();
