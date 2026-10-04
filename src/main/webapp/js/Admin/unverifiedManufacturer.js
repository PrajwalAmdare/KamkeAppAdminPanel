document.addEventListener("DOMContentLoaded",()=>fetchVerified());
let manufacturers=[];
function fetchVerified(){
 fetch("api/admin/getUnverifiedManufacturers")
  .then(r=>r.json()).then(d=>{
   if(d.status==="success"&&d.data)populate(d.data);
   else document.getElementById("tableBody").innerHTML=
    '<tr><td colspan="6" class="text-center text-danger">No verified manufacturers.</td></tr>';
  });
}
function populate(list){
 manufacturers=list;const tb=document.getElementById("tableBody");tb.innerHTML="";
   list.forEach((m,i)=>{
    let createdAt = m.createdAt || "";
    let date = createdAt ? createdAt.split("T")[0] : "N/A";
    let time = createdAt ? (createdAt.split("T")[1] ? createdAt.split("T")[1].split(".")[0] : "") : "";
    let signupAt = date !== "N/A" ? date + " " + time : "N/A";
    tb.innerHTML+=`
     <tr>
      <td>${i+1}</td><td>${m.username}</td><td>${m.name}</td>
      <td>${m.mobileNo}</td><td>${m.email}</td><td>${m.address}</td><td>${signupAt}</td>
      <td><button class="action-btns" onclick="view(${m.id})"><i class="fa-solid fa-eye" style="color:green"></i></button></td>
     </tr>`;
   });
}
function view(id){
 const m=manufacturers.find(x=>x.id===id);if(!m)return;
 ["username","name","mobileNo","email","address"].forEach(f=>document.getElementById(f).value=m[f]||"N/A");
 $("#manufacturerModal").modal("show");
 document.getElementById("deleteBtn").onclick=()=>del(id);
}
function del(id){
 if(!confirm("Delete manufacturer?"))return;
 fetch(`api/admin/deleteManufacturer/${id}`,{method:"DELETE"})
  .then(r=>r.json()).then(d=>{alert(d.message);fetchVerified();closeModal();});
}
function searchTable(){ /* identical */ }
function closeModal(){ $("#manufacturerModal").modal("hide"); }
