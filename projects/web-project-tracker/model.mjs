export const statuses=["Planned","Active","Completed"];
export const seed=[
 {id:"p1",name:"Kitchen cabinet refresh",client:"Morgan Example",status:"Active",due:"2027-01-18",budgetCents:420000},
 {id:"p2",name:"Bathroom fixtures",client:"Jordan Example",status:"Active",due:"2027-01-25",budgetCents:275000},
 {id:"p3",name:"Hallway repaint",client:"Avery Example",status:"Planned",due:"2027-02-02",budgetCents:165000},
 {id:"p4",name:"Deck inspection",client:"Casey Example",status:"Planned",due:"2027-02-10",budgetCents:75000},
 {id:"p5",name:"Entryway repairs",client:"Taylor Example",status:"Completed",due:"2026-12-19",budgetCents:125000}
];
export function validateProject(input){
 const name=String(input.name??"").trim(),client=String(input.client??"").trim();
 if(!name||!client||name.length>80||client.length>80)throw Error("Enter a project and client name (1–80 characters).");
 if(!statuses.includes(input.status))throw Error("Choose a valid status.");
 const due=String(input.due??"");
 if(!/^\d{4}-\d{2}-\d{2}$/.test(due)||!Number.isFinite(Date.parse(due))||new Date(due+"T00:00:00Z").toISOString().slice(0,10)!==due)throw Error("Enter a valid due date.");
 const budget=String(input.budget??"").trim();
 if(!/^\d+(\.\d{1,2})?$/.test(budget)||Number(budget)>10000000)throw Error("Enter a budget from $0 to $10,000,000 with up to two decimals.");
 const [whole,fraction=""]=budget.split(".");
 return {name,client,status:input.status,due,budgetCents:Number(whole)*100+Number(fraction.padEnd(2,"0"))};
}
export function filterProjects(projects,query="",status=""){
 const q=query.trim().toLowerCase();
 return projects.filter(p=>(!status||p.status===status)&&(!q||p.name.toLowerCase().includes(q)||p.client.toLowerCase().includes(q)));
}
export function summarize(projects){
 return projects.reduce((a,p)=>({...a,[p.status]:a[p.status]+1,budgetCents:a.budgetCents+p.budgetCents}),{Planned:0,Active:0,Completed:0,budgetCents:0});
}
export function loadProjects(storage){
 try{
   const raw=storage.getItem("fieldwork.projects.v1");
   if(raw===null)return structuredClone(seed);
   const parsed=JSON.parse(raw);
   if(!Array.isArray(parsed))throw Error("Invalid records");
   const ids=new Set();
   return parsed.map(p=>{
     if(typeof p.id!=="string"||!p.id||ids.has(p.id)||!Number.isSafeInteger(p.budgetCents)||p.budgetCents<0)throw Error("Invalid record");
     ids.add(p.id);return{id:p.id,...validateProject({...p,budget:(p.budgetCents/100).toFixed(2)})};
   });
 }catch{return structuredClone(seed);}
}
export function upsertProject(projects,input,id=null){
 const clean=validateProject(input);
 if(id!==null){if(!projects.some(p=>p.id===id))throw Error("Project not found.");return projects.map(p=>p.id===id?{id,...clean}:p);}
 return [...projects,{id:globalThis.crypto.randomUUID(),...clean}];
}
