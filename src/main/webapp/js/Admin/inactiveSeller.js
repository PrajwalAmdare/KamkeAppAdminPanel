document.addEventListener("DOMContentLoaded",()=>fetchUnverified());

let sellers = [];
function fetchUnverified(){
 fetch("api/admin/getUnverifiedSellers")
  .then(r=>r.json()).then(d=>{
   if(d.status==="success"&&d.data)populate(d.data);
   else document.getElementById("tableBody").innerHTML=
     '<tr><td colspan="7" class="text-center text-danger">No unverified sellers.</td></tr>';
  });
}
function populate(list){
 sellers=list;
 const tbody=document.getElementById("tableBody");
 tbody.innerHTML="";
 list.forEach((s,i)=>{
    let createdAt = s.createdAt || "";
    let date = createdAt ? createdAt.split("T")[0] : "N/A";
    let time = createdAt ? (createdAt.split("T")[1] ? createdAt.split("T")[1].split(".")[0] : "") : "";
    let signupAt = date !== "N/A" ? date + " " + time : "N/A";
  tbody.innerHTML+=`
   <tr>
     <td>${i+1}</td><td>${s.username}</td><td>${s.name}</td><td>${s.mobileNo}</td>
     <td>${s.email}</td><td>${s.address}</td><td>${signupAt}</td>
     <td>
       <button class="action-btns" onclick="openModal(${s.id})"><i class="fa-solid fa-eye" style="color:green"></i></button>
     </td>
   </tr>`;
 });
}
function openModal(id){
 const s=sellers.find(x=>x.id===id);
 if(!s)return;
 ["username","name","mobileNo","email","address"].forEach(f=>{
  document.getElementById(f).value=s[f]||"N/A";
 });
 $("#sellerModal").modal("show");
 document.getElementById("approveBtn").onclick=()=>approve(id);
 document.getElementById("rejectBtn").onclick=()=>reject(id);
}
function approve(id){
 if(!confirm("Approve this seller?"))return;
 fetch(`api/admin/updateSellerStatus?id=${id}`,{method:"POST"})
  .then(r=>r.json()).then(d=>{alert(d.message);fetchUnverified();closeModal();});
}
function reject(id){
 if(!confirm("Reject this seller?"))return;
 fetch(`api/admin/deleteSeller/${id}`,{method:"DELETE"})
  .then(r=>r.json()).then(d=>{alert(d.message);fetchUnverified();closeModal();});
}
function searchTable(){ /* same as verified script */ }
function closeModal(){ $("#sellerModal").modal("hide"); }
