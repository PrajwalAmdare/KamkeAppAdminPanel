document.addEventListener("DOMContentLoaded", () => fetchVerifiedSellers());

let sellers = [];           // store globally
let selectedId = null;      // for delete

function fetchVerifiedSellers() {
 fetch("api/admin/getVerifiedSellers")
  .then(r => r.json())
  .then(d => {
    if (d.status === "success" && d.data) populateTable(d.data);
    else document.getElementById("tableBody").innerHTML =
      '<tr><td colspan="7" class="text-center text-danger">No verified sellers found.</td></tr>';
  })
  .catch(err => console.error(err));
}

function populateTable(list){
 const tbody = document.getElementById("tableBody");
 tbody.innerHTML = "";
 sellers = list;
 list.forEach((s,i)=>{
    let createdAt = s.createdAt || "";
    let date = createdAt ? createdAt.split("T")[0] : "N/A";
    let time = createdAt ? (createdAt.split("T")[1] ? createdAt.split("T")[1].split(".")[0] : "") : "";
    let signupAt = date !== "N/A" ? date + " " + time : "N/A";
   tbody.innerHTML += `
     <tr>
       <td>${i+1}</td>
       <td>${s.username}</td>
       <td>${s.name}</td>
       <td>${s.mobileNo}</td>
       <td>${s.email}</td>
       <td>${s.address}</td>
       <td>${signupAt}</td>
       <td>
         <button class="action-btns" onclick="viewSeller(${s.id})">
           <i class="fa-solid fa-eye" style="color:green"></i>
         </button>
       </td>
     </tr>`;
 });
}

function viewSeller(id){
 const s = sellers.find(x=>x.id===id);
 if(!s){alert("Seller not found");return;}
 selectedId = id;
 ["username","name","mobileNo","email","sellerType",
  "shopName","shopOpen","shopClose","address"].forEach(f=>{
   document.getElementById(f).value = s[f] || "N/A";
 });
 $("#sellerModal").modal("show");
 document.getElementById("deleteBtn").onclick=()=>deleteSeller(id);
}

function deleteSeller(id){
 if(!confirm("Delete this seller?"))return;
 fetch(`api/admin/deleteSeller/${id}`,{method:"DELETE"})
  .then(r=>r.json())
  .then(d=>{alert(d.message);fetchVerifiedSellers();closeModal();})
  .catch(err=>console.error(err));
}

function searchTable(){
 const key = document.getElementById("searchBox").value.toLowerCase();
 document.querySelectorAll("#verifiedSellerTable tbody tr").forEach(r=>{
   r.style.display = r.textContent.toLowerCase().includes(key)?"":"none";
 });
}
function closeModal(){ $("#sellerModal").modal("hide"); }
