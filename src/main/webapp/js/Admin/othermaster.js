/**
 * 
 */
/**
 * 
 */
$(document).ready(function(){
	
    $("#savebtn").click(function(event){
        event.preventDefault();
        ajaxPost();
    });  

    function ajaxPost() {
        var formData = {
            qualificationName: $("input[name='qualificationName']").val(),
        };

        console.log(formData);
		
	
        $.ajax({
            type: "POST",
            contentType: "application/json",
            url: "api/admin/qualification",
            data: JSON.stringify(formData),
            datatype: "application/text",
            success: function(data) {

                if (data) {
                    alert("!!! Registered Successfully !!!!");
                    location.reload();
                }
                console.log(data);
            },
            error: function(error) {
                console.log("Error:", error);
                alert("Something went wrong! Please try again.");
            }
        });
    }
	
	// 🔹 Fetch Qualifications (Load Data in Table)
	   $("#viewbtn").click(function () {
	       fetchQualifications();
	   });

	   function fetchQualifications() {
	       $.ajax({
	           type: "GET",
	           url: "/api/admin/qualifications", // Ensure this matches your backend route
	           dataType: "json",
	           success: function (response) {
	               if (response.status === "success") {
					console.log(response)
					alert(response.message)
	                   var tableBody = $("#tableBody");
	                   tableBody.empty(); // Clear existing table data

	                   $.each(response.data, function (index, qualification) {
	                       var row = `<tr>
	                           <th scope="row">${qualification.id}</th>
	                           <td>${qualification.qualificationName}</td>
	                           <td class="action-button">
	                               <button class="action-btns delete-btn" data-id="${qualification.id}">
	                                   <i class="fa-solid fa-trash" style="color: red;"></i>
	                               </button>
	                           </td>
	                       </tr>`;
	                       tableBody.append(row);
	                   });
	               } else {
	                   alert("Error: " + response.message);
	               }
	           },
	           error: function () {
	               alert("Failed to load qualifications.");
	           }
	       });
	   
	   }



	    // 🔹 Delete Qualification
		$(document).on("click", ".delete-btn", function () {
		    var qualificationId = $(this).data("id"); // Get ID from button

		    if (confirm("Are you sure you want to delete this qualification?")) {
		        $.ajax({
		            type: "DELETE",
		            url: "api/admin/qualification/" + qualificationId, // Match the controller mapping
		            success: function (response) {
		                if (response.status === "success") {
		                    alert("Qualification deleted successfully!");
		                    fetchQualifications(); // Refresh the table after deletion
		                } else {
		                    alert("Error: " + response.message);
		                }
		            },
		            error: function () {
		                alert("Failed to delete qualification.");
		            }
		        });
		    }
		});
		
		
	});
	$(document).ready(function(){
		$("#memberservice").click(function(event){
							       event.preventDefault();
							       ajaxPost();
							   });  

							   function ajaxPost() {
							       var formData = {
							           membershipType: $("input[name='membershipType']").val(),
							       };

							       console.log(formData);
								

							       $.ajax({
							           type: "POST",
							           contentType: "application/json",
							           url: "api/admin/memberServiceMaster",
							           data: JSON.stringify(formData),
							           datatype: "application/text",
							           success: function(data) {

							               if (data) {
							                   alert("!!! Registered Successfully !!!!");
							                   location.reload();
							               }
							               console.log(data);
							           },
							           error: function(error) {
							               console.log("Error:", error);
							               alert("Something went wrong! Please try again.");
							           }
							       });
							   }
							   
							   $("#memberserviceview").click(function () {
							          fetchMembership();
							      });

							      function fetchMembership() {
							          $.ajax({
							              type: "GET",
							              url: "/api/admin/memberServiceMasters", // Ensure this matches backend
							              dataType: "json",
							              success: function (response) {
							                  if (response.status === "success") {
												console.log(response)
												alert(response.message)
							                      var tableBody1 = $("#tableBody1");
							                      tableBody1.empty(); // Clear table before adding new data

							                      $.each(response.data, function (index, qualification1) {
							                          var row = `<tr>
							                              <th scope="row">${qualification1.id}</th> <!-- Corrected index -->
							                              <td>${qualification1.membershipType}</td>
							                              <td class="action-button">
							                                  <button class="action-btns delete-btn1" data-id="${qualification1.id}">
							                                      <i class="fa-solid fa-trash" style="color: red;"></i>
							                                  </button>
							                              </td>
							                          </tr>`;
							                          tableBody1.append(row);
							                      });
							                  } else {
							                      alert("Error: " + response.message);
							                  }
							              },
							              error: function () {
							                  alert("Failed to load membership data.");
							              }
							          });
							      }





							    // 🔹 Delete Qualification
								$(document).on("click", ".delete-btn1", function () {
								    var memberID = $(this).data("id"); // Get ID from button

								    if (confirm("Are you sure you want to delete this qualification?")) {
								        $.ajax({
								            type: "DELETE",
								            url: "api/admin/memberServiceMaster/" + memberID, // Match the controller mapping
								            success: function (response) {
								                if (response.status === "success") {
								                    alert("MembershipPlan deleted successfully!");
								                    fetchMembership(); // Refresh the table after deletion
								                } else {
								                    alert("Error: " + response.message);
								                }
								            },
								            error: function () {
								                alert("Failed to delete qualification.");
								            }
								        });
								    }
								});
		
		
	});
	$(document).ready(function(){
		$("#sellersave").click(function(event){
								       event.preventDefault();
								       ajaxPost();
								   });  



								   function ajaxPost() {
								       var formData = {
								           sellerType: $("#sellerType").val(),
								       };

								       console.log(formData);
									

								       $.ajax({
								           type: "POST",
								           contentType: "application/json",
								           url: "api/admin/sellerType",
								           data: JSON.stringify(formData),
								           datatype: "application/text",
								           success: function(data) {

								               if (data) {
								                   alert("!!! Saller Saved  Successfully !!!!");
								                   location.reload();
								               }
								               console.log(data);
								           },
								           error: function(error) {
								               console.log("Error:", error);
								               alert("Something went wrong! Please try again.");
								           }
								       });
								   }
								   
								   $("#sellerview").click(function () {
								          fetchseller();
								      });

								      function fetchseller() {
								          $.ajax({
								              type: "GET",
								              url: "/api/admin/sellerTypes", // Ensure this matches backend
								              dataType: "json",
								              success: function (response) {
								                  if (response.status === "success") {
													console.log(response)
													alert(response.message)
								                      var tableBody2 = $("#tableBody2");
								                      tableBody2.empty(); // Clear table before adding new data

								                      $.each(response.data, function (index, qualification2) {
								                          var row = `<tr>
								                              <th scope="row">${qualification2.id}</th> <!-- Corrected index -->
								                              <td>${qualification2.sellerType}</td>
								                              <td class="action-button">
								                                  <button class="action-btns delete-btn2" data-id="${qualification2.id}">
								                                      <i class="fa-solid fa-trash" style="color: red;"></i>
								                                  </button>
								                              </td>
								                          </tr>`;
								                          tableBody2.append(row);
								                      });
								                  } else {
								                      alert("Error: " + response.message);
								                  }
								              },
								              error: function () {
								                  alert("Failed to load membership data.");
								              }
								          });
								      }





								    // 🔹 Delete seller
									$(document).on("click", ".delete-btn2", function () {
									    var sellerID = $(this).data("id"); // Get ID from button

									    if (confirm("Are you sure you want to delete this qualification?")) {
									        $.ajax({
									            type: "DELETE",
									            url: "api/admin/sellerType/" + sellerID, // Match the controller mapping
									            success: function (response) {
									                if (response.status === "success") {
									                    alert("Seller deleted successfully!");
									                   fetchseller(); // Refresh the table after deletion
									                } else {
									                    alert("Error: " + response.message);
									                }
									            },
									            error: function () {
									                alert("Failed to delete qualification.");
									            }
									        });
									    }
									});
			
			
			
		});
		
	
	
	

