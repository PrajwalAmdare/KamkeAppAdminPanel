function bannerImagesPreviews() {
	bannerImagesPreview.src = URL.createObjectURL(event.target.files[0]);
	bannerImagesPreview.style.height = "250px";
	bannerImagesPreview.style.width = "100%";
	bannerImagesPreview.style.margin = "0px"
	bannerImagesPreview.style.borderRadius = "20px"
}


function preview() {
	bannerImagesPreview.src = URL.createObjectURL(event.target.files[0]);
	bannerImagesPreview.style.height = "200px";
	bannerImagesPreview.style.width = "300px";

}


$(document).ready(function() {
	 

    $('#saveBtn').click(function(event) {
        event.preventDefault();
        
        // Create a FormData object
        var formData = new FormData();

        // Get the file from the input field
        var fileInput = $('#bannerImages')[0].files[0];
        if (!fileInput) {
            alert("Please select a file before submitting.");
            return;
        }

        // Append the file to the FormData object with key 'photo'
        formData.append("image", fileInput);

        // Perform AJAX request
        $.ajax({
            type: 'POST',
            url: 'api/admin/saveBannerImage', // Ensure this matches your Spring Boot endpoint
            data: formData,
            processData: false, // Prevents jQuery from automatically transforming the data
            contentType: false, // Needed for FormData to work
            success: function(response) {
                alert(response.message); // Assuming the response contains a 'message' field
                location.reload();
            },
            error: function(xhr, status, error) {
                console.log(xhr.responseText);
                alert('An error occurred while saving the data.');
            }
        });
    });
});


// Example: Using the fetched directory for image paths
/*function fetchBannerImages() {
  $.ajax({
    url: 'api/admin/getAllBannerImages', // API endpoint
    type: 'GET',
    dataType: 'json',
    success: function (response) {
      if (response.status === 'success' && response.data.length > 0) {
        let bannerTableBody = $('#bannerTableBody');
        bannerTableBody.empty(); // Clear existing rows

        $.each(response.data, function (index, item) {
          let row = $('<tr></tr>'); // Create a new table row
 const bannerImagesPreview = item.bannerImages ? `uploads/${item.bannerImages}` : '';
          // Sr No column
          row.append('<td>' + (index + 1) + '</td>');

          // Image column with preview
          let imgCell = $('<td></td>');
          let img = $('<img />')
            .attr('src', bannerImagesPreview) // Use dynamic directory
            .attr('alt', 'Advertisment Image')
            .css({
              width: '300px',
              height: 'auto',
              cursor: 'pointer',
              border: '1px solid #ddd',
              borderRadius: '4px',
              padding: '5px'
            });
          imgCell.append(img);
          row.append(imgCell);

          // Action column (Edit and Delete)
          let actionCell = $('<td></td>');
          let deleteButton = $('<button></button>')
            .addClass('btn btn-danger')
            .text('Delete')
            .on('click', function () {
              deleteBannerImage(item.id, row);
            });

          actionCell.append(deleteButton);
          row.append(actionCell);

          // Append the row to the table body
          bannerTableBody.append(row);
        });
      } else {
        console.error('No Advertisment images found.');
      }
    },
    error: function (xhr, status, error) {
      console.error('Error fetching Advertisment images:', error);
    }
  });
}*/
$(document).ready(function(){


	    $.ajax({
	        url: 'api/admin/getAllBannerImages', // Change this to your backend servlet
	        type: 'GET',
	        dataType: 'json',
	        success: function (response) {


	            let mytbody = $('#bannerTableBody');
	            mytbody.empty();

	            if (response.data && Array.isArray(response.data)) {
					response = response.data;
	                $.each(response, function(index, image) 
					{


	                    let row = `<tr>
	                        <td>${image.id}</td>
	                        <td><img src="uploads/${image.bannerImages}" width="100" height="50"></td>
	                        <td><button type="button" class="action-btns delete-btn" data-toggle="modal" style="border:none; outline:none; padding-left:20px; background-color:#fff;" data-id="${image.id}"><i class="fa-solid fa-trash" style="color: green; border:none; outline:none;"></i></button></td>
							
	                    </tr>`;
	                    mytbody.append(row);
	                });
	            } else {
	                mytbody.append(`<tr><td colspan="3" class="text-center">No banner images found.</td></tr>`);
	            }
	        },
	        error: function() {
	            alert('Error fetching banner images.');
	        }
	    });
});
	

$(document).on('click', '.delete-btn', function () {
    const button = $(this);
    const bannerId = button.data('id'); // Get ID from button
    const row = button.closest('tr'); // Get row to remove

    if (!confirm('Are you sure you want to delete this Banner image?')) {
        return;
    }

    $.ajax({
        url: '/api/admin/deleteBannerImage',  // Ensure this matches your Spring Boot endpoint
        type: 'POST',
        data: { id: bannerId },  // Sending ID as form data
        success: function (response) {
            console.log("Delete Response:", response);
            if (response.status === 'success') {
               // row.remove(); // Remove the row from the table
                alert('Banner image deleted successfully.');
            } else {
                alert('Failed to delete Banner image: ' + response.message);
            }
        },
        error: function (xhr, status, error) {
            console.error('Error deleting Bannner image:', error);
            alert('An error occurred while deleting the Banner image.');
        }
    });
});




