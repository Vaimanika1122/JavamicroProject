const $ = (s, root=document) => root.querySelector(s);
const $$ = (s, root=document) => [...root.querySelectorAll(s)];
const homeView = $('#home-view'), gameView = $('#game-view');
const panels = {rps:$('#rps-panel'), hanoi:$('#hanoi-panel'), hangman:$('#hangman-panel')};
const gameInfo = {
  rps:['QUICK MATCH','Rock Paper Scissors','Make your move. Choose rock, paper, or scissors.'],
  hanoi:['PUZZLE MODE','Tower of Hanoi','A little patience goes a long way. Move every disk to tower C.'],
  hangman:['WORD CHALLENGE','Hangman','Find the hidden word before you run out of chances.']
};
function openGame(name){
  homeView.classList.remove('active'); gameView.classList.add('active');
  Object.entries(panels).forEach(([key,p])=>p.hidden=key!==name);
  $('#game-eyebrow').textContent=gameInfo[name][0]; $('#game-title').textContent=gameInfo[name][1]; $('#game-subtitle').textContent=gameInfo[name][2];
  window.scrollTo({top:0,behavior:'smooth'});
}
function goHome(){gameView.classList.remove('active');homeView.classList.add('active');window.scrollTo({top:0,behavior:'smooth'});}
$$('[data-open]').forEach(b=>b.addEventListener('click',()=>openGame(b.dataset.open)));
$$('[data-home]').forEach(b=>b.addEventListener('click',e=>{e.preventDefault();goHome();}));
$$('.nav-link[href="#about"]').forEach(a=>a.addEventListener('click',()=>{if(!homeView.classList.contains('active'))goHome();}));

// Rock Paper Scissors
const rpsEmoji={rock:'✊',paper:'✋',scissors:'✌️'};
let rpsPlayer=0,rpsComputer=0,rpsRound=1;
function updateRps(){ $('#rps-player-score').textContent=rpsPlayer;$('#rps-computer-score').textContent=rpsComputer;$('#rps-round').textContent=rpsRound; }
$$('[data-choice]').forEach(btn=>btn.addEventListener('click',()=>{
  const player=btn.dataset.choice, choices=Object.keys(rpsEmoji), computer=choices[Math.floor(Math.random()*3)];
  $('#player-pick').textContent=rpsEmoji[player];$('#computer-pick').textContent=rpsEmoji[computer];
  let result;
  if(player===computer)result='It’s a tie. Play again!';
  else if((player==='rock'&&computer==='scissors')||(player==='paper'&&computer==='rock')||(player==='scissors'&&computer==='paper')){rpsPlayer++;result='You win this round! ✨';}
  else{rpsComputer++;result='Computer wins this round.';}
  $('#rps-result').textContent=result;rpsRound++;updateRps();
}));
$('#rps-reset').addEventListener('click',()=>{rpsPlayer=0;rpsComputer=0;rpsRound=1;updateRps();$('#player-pick').textContent='?';$('#computer-pick').textContent='?';$('#rps-result').textContent='Choose your move to start!';});

// Tower of Hanoi
let towers=[], diskCount=4, moves=0, selectedTower=null, hanoiWon=false;
const diskColors=['#70d9b7','#9d8cf6','#ff9388','#f5c66b','#70bde8'];
function initHanoi(){
  diskCount=Number($('#hanoi-level').value);towers=[Array.from({length:diskCount},(_,i)=>diskCount-i),[],[]];moves=0;selectedTower=null;hanoiWon=false;
  $('#hanoi-moves').textContent='0';$('#hanoi-best').textContent=2**diskCount-1;$('#hanoi-feedback').textContent='Move all disks from tower A to tower C.';$('#hanoi-feedback').classList.remove('success');renderHanoi();
}
function renderHanoi(){
  $$('.tower').forEach((tower,i)=>{
    tower.classList.toggle('selected',selectedTower===i);
    const stack=$('.disk-stack',tower);stack.innerHTML='';
    towers[i].forEach(size=>{const disk=document.createElement('div');disk.className='hanoi-disk';disk.style.width=`${25+size*(62/(diskCount+1))}%`;disk.style.background=diskColors[size-1];disk.title=`Disk ${size}`;stack.appendChild(disk);});
  });
}
$$('.tower').forEach(t=>t.addEventListener('click',()=>{
  if(hanoiWon)return;const target=Number(t.dataset.tower);
  if(selectedTower===null){if(!towers[target].length){$('#hanoi-feedback').textContent='That tower is empty. Select a tower with a disk.';return;}selectedTower=target;$('#hanoi-feedback').textContent='Now choose where to place the disk.';renderHanoi();return;}
  if(selectedTower===target){selectedTower=null;$('#hanoi-feedback').textContent='Selection cleared. Choose a tower.';renderHanoi();return;}
  const disk=towers[selectedTower][towers[selectedTower].length-1], top=towers[target][towers[target].length-1];
  if(top!==undefined&&disk>top){$('#hanoi-feedback').textContent='Not allowed: a larger disk cannot sit on a smaller disk.';selectedTower=null;renderHanoi();return;}
  towers[target].push(towers[selectedTower].pop());moves++;$('#hanoi-moves').textContent=moves;selectedTower=null;
  if(towers[2].length===diskCount){hanoiWon=true;$('#hanoi-feedback').textContent=`Puzzle solved in ${moves} moves! ${moves===2**diskCount-1?'Perfect — minimum moves!':'Can you do it in fewer moves?'}`;$('#hanoi-feedback').classList.add('success');}
  else $('#hanoi-feedback').textContent='Nice move. Keep going!';
  renderHanoi();
}));
$('#hanoi-level').addEventListener('change',initHanoi);$('#hanoi-reset').addEventListener('click',initHanoi);

// Hangman
const wordBank=[
  {word:'KEYBOARD',category:'TECHNOLOGY',hint:'You use it to type.'},
  {word:'RAINBOW',category:'NATURE',hint:'It appears in the sky after rain.'},
  {word:'LIBRARY',category:'PLACES',hint:'A quiet place full of books.'},
  {word:'PINEAPPLE',category:'FOOD',hint:'A tropical fruit with a spiky outside.'},
  {word:'ELEPHANT',category:'ANIMALS',hint:'A large animal with a trunk.'},
  {word:'SUNSHINE',category:'NATURE',hint:'Bright light from the sun.'},
  {word:'BACKPACK',category:'EVERYDAY',hint:'You carry your books in it.'},
  {word:'MOUNTAIN',category:'NATURE',hint:'A very high landform.'},
  {word:'CHOCOLATE',category:'FOOD',hint:'A sweet treat made from cocoa.'},
  {word:'NOTEBOOK',category:'EVERYDAY',hint:'You write your notes in it.'}
];
let currentWord,guessed=new Set(),mistakes=0,hangDone=false;
const parts=['hm-head','hm-body','hm-arm1','hm-arm2','hm-leg1','hm-leg2'];
function newHangman(){
  let next;do{next=wordBank[Math.floor(Math.random()*wordBank.length)];}while(next===currentWord&&wordBank.length>1);
  currentWord=next;guessed=new Set();mistakes=0;hangDone=false;
  $('#hm-category').textContent='CATEGORY: '+currentWord.category;$('#hm-mistakes').textContent='0 / 6';$('#hm-message').textContent='Guess a letter to reveal the word.';$('#hm-hint').textContent='Hint: '+currentWord.hint;
  parts.forEach(id=>$('#'+id).classList.remove('visible'));renderHangman();
}
function renderHangman(){
  const slots=$('#hm-word');slots.innerHTML='';
  [...currentWord.word].forEach(letter=>{const s=document.createElement('span');s.className='word-slot';s.textContent=guessed.has(letter)||hangDone?letter:'';slots.appendChild(s);});
  const keyboard=$('#hm-keyboard');keyboard.innerHTML='';
  'ABCDEFGHIJKLMNOPQRSTUVWXYZ'.split('').forEach(letter=>{const b=document.createElement('button');b.className='key-btn';b.textContent=letter;b.disabled=guessed.has(letter)||hangDone;if(guessed.has(letter))b.classList.add(currentWord.word.includes(letter)?'correct':'wrong');b.addEventListener('click',()=>guessLetter(letter));keyboard.appendChild(b);});
}
function guessLetter(letter){
  if(guessed.has(letter)||hangDone)return;guessed.add(letter);
  if(!currentWord.word.includes(letter)){mistakes++;parts[mistakes-1]&&$('#'+parts[mistakes-1]).classList.add('visible');}
  $('#hm-mistakes').textContent=`${mistakes} / 6`;
  const won=[...currentWord.word].every(l=>guessed.has(l));
  if(won){hangDone=true;$('#hm-message').textContent='You got it! Brilliant guessing. ✨';}
  else if(mistakes>=6){hangDone=true;$('#hm-message').textContent=`Game over! The word was ${currentWord.word}.`;}
  else $('#hm-message').textContent=currentWord.word.includes(letter)?'Good guess! Keep going.':'Not quite. Try another letter.';
  renderHangman();
}
document.addEventListener('keydown',e=>{if(gameView.classList.contains('active')&&!panels.hangman.hidden&&/^[a-z]$/i.test(e.key))guessLetter(e.key.toUpperCase());});
$('#hm-new').addEventListener('click',newHangman);

initHanoi();newHangman();updateRps();
