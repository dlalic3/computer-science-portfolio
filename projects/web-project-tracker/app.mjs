import{loadProjects,filterProjects,summarize,upsertProject}from"./model.mjs";
const $=id=>document.getElementById(id);
const money=new Intl.NumberFormat("en-US",{style:"currency",currency:"USD"});
const fmt=new Intl.DateTimeFormat("en-US",{month:"short",day:"numeric",year:"numeric",timeZone:"UTC"});
let projects=loadProjects(localStorage),editing=null;
const dialog=$("editor"),form=$("project-form");
function note(message){$("notice").textContent=message;}
function persist(next){
 try{localStorage.setItem("fieldwork.projects.v1",JSON.stringify(next));projects=next;return true;}
 catch{note("Changes could not be saved. Check browser storage settings.");return false;}
}
function element(tag,text,cls){const e=document.createElement(tag);if(text!==undefined)e.textContent=text;if(cls)e.className=cls;return e;}
function render(){
 const s=summarize(projects);for(const status of ["Active","Planned","Completed"])$(status.toLowerCase()).textContent=s[status];
 $("budget").textContent=money.format(s.budgetCents/100);
 const list=filterProjects(projects,$("search").value,$("filter").value);$("count").textContent=list.length+" of "+projects.length+" projects";
 const body=$("rows");body.replaceChildren();$("empty").hidden=list.length>0;
 for(const p of list){
  const row=element("tr"),name=element("td"),state=element("td"),actions=element("td"),buttons=element("div",undefined,"actions");
  name.append(element("span",p.name,"project-name"),element("span",p.client,"client"));
  state.append(element("span",p.status,"pill "+p.status.toLowerCase()));
  const edit=element("button","Edit","action"),del=element("button","Delete","action delete");
  edit.type=del.type="button";edit.setAttribute("aria-label","Edit "+p.name);del.setAttribute("aria-label","Delete "+p.name);
  edit.addEventListener("click",()=>open(p));del.addEventListener("click",()=>{
   if(!window.confirm("Delete "+p.name+"?"))return;
   if(persist(projects.filter(x=>x.id!==p.id))){render();note("Project deleted.");}
  });
  buttons.append(edit,del);actions.append(buttons);
  row.append(name,state,element("td",fmt.format(new Date(p.due+"T00:00:00Z"))),element("td",money.format(p.budgetCents/100)),actions);
  body.append(row);
 }
}
function open(p=null){
 editing=p?.id??null;form.reset();$("editor-title").textContent=p?"Edit project":"New project";$("form-error").textContent="";
 if(p){$("name").value=p.name;$("client").value=p.client;$("status").value=p.status;$("due").value=p.due;$("amount").value=(p.budgetCents/100).toFixed(2);}
 dialog.showModal();$("name").focus();
}
$("new").addEventListener("click",()=>open());for(const id of ["cancel","cancel-bottom"])$(id).addEventListener("click",()=>dialog.close());
$("search").addEventListener("input",render);$("filter").addEventListener("change",render);
form.addEventListener("submit",event=>{
 event.preventDefault();$("form-error").textContent="";
 try{const next=upsertProject(projects,Object.fromEntries(new FormData(form)),editing);if(!persist(next)){$("form-error").textContent="Unable to save. Check browser storage settings.";return;}dialog.close();render();note(editing?"Project updated.":"Project created.");}
 catch(e){$("form-error").textContent=e.message;}
});
render();
