let currETag = null;
let cachedRentals = [];

async function fetchRentalInfo() {
  const url = 'http://localhost:8080/rentals';

  const headers = new Headers();
  headers.append('Accept', 'application/json');

  // check if theres alr an etag, if yes, add it to req header
  if (currETag) {
    headers.append('If-None-Match', currETag);
  }

  try {
    const response = await fetch(url, {
      method: 'GET',
      headers: headers,
      cache: 'no-store' 
    });

    const httpStatus = document.getElementById('rentalStatusDisplay');
    if (httpStatus) httpStatus.innerText = response.status;

    if (response.status === 304) {
      console.log("304: getting cached data");
      makeTable(cachedRentals, 'rentalTable', 'rental');

    } else if (response.ok) {
      console.log("200: getting new data");

      const newEtag = response.headers.get('ETag');
      if (newEtag) {
        currETag = newEtag;
        const etagSpan = document.getElementById('rentalEtagDisplay');
        if (etagSpan) etagSpan.innerText = currETag;
      }

      cachedRentals = await response.json();
      document.getElementById('rentalInfo').textContent = JSON.stringify(cachedRentals);
      makeTable(cachedRentals, 'rentalTable', 'rental');

    } else {
      console.error(`Server returned an error: ${response.status} ${response.statusText}`);
    }
  } catch (error) {
    console.error('Error fetching rental info:', error);
  }
}

function makeTable(data, divId, type) {
  const container = document.getElementById(divId);
  container.innerHTML = '';

  const table = document.createElement('table');
  table.setAttribute('border', '1');
  table.className = 'rental-table';

  const thead = document.createElement('thead');
  if (type === 'rental') {
    thead.innerHTML = `
      <tr class="rental-table-header">
        <th>ID</th>
        <th>Customer Name</th>
        <th>Movie ID</th>
        <th>Rental Date</th>
        <th>Status</th>
      </tr>`;
  } else {
    thead.innerHTML = `
      <tr class="movie-table-header">
        <th>Movie ID</th>
        <th>Title</th>
        <th>Genre</th>
        <th>Release Year</th>
        <th>Availability</th>
      </tr>`;
  }
  table.appendChild(thead);

  const tbody = document.createElement('tbody');
  data.forEach(item => {
    const row = document.createElement('tr');

    if (type === 'rental') {
      row.innerHTML = `
        <td>${item.id}</td>
        <td>${item.custName}</td>
        <td>${item.movieId}</td>
        <td>${item.rentalDate}</td>
        <td style="text-transform: uppercase; color: ${item.status === 'ACTIVE' ? 'green' : 'black'};">
          ${item.status}
        </td>`;
    } else {
      row.innerHTML = `
        <td>${item.movieId}</td>
        <td>${item.title}</td>
        <td>${item.genre}</td>
        <td>${item.releaseYear}</td>
        <td style="color: ${item.availability ? 'green' : 'black'};">
          ${item.availability ? 'Available' : 'Not Available'}
        </td>`;
    }
    tbody.appendChild(row);
  });

  table.appendChild(tbody);
  container.appendChild(table);
}

function fetchMovies() {
  const url = 'http://localhost:8081/movies';
  console.log('Fetching movie info from: ' + url);
  fetch(url, {
    method: 'GET',
    headers: {
      'Accept': 'application/json'
    }
  })
    .then(response => {
      if (response.status === 200) {
        console.log("response 200");

        return response.json();
      } else {
        console.error(`Server returned an error: ${response.status} ${response.statusText}`);
      }
    })
    .then(data => {
      if (data) {
        document.getElementById('moviesInfo').textContent = JSON.stringify(data);
        makeTable(data, 'movieTable', 'movie');
      }
    })
    .catch(error => console.error('Error fetching movie info:', error));
}


function addRental(event) {
  event.preventDefault();
  const statusDisplay = document.getElementById('addRentalStatus');
  statusDisplay.innerText = '';

  const rentalData = {
    custName: document.getElementById('custName').value,
    movieId: document.getElementById('movieId').value,
    status: document.getElementById('rentalStatus').value,
    rentalDate: new Date().toISOString().split('T')[0]
  };

  console.log("rentalData = ", rentalData);

  fetch('http://localhost:8080/rentals', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Accept': 'application/json'
    },
    body: JSON.stringify(rentalData)
  })
    .then(response => {
      statusDisplay.innerText = response.status;
      if (response.status === 201) {
        alert('New rental added!');
        fetchRentalInfo();
        fetchMovies();

        // statusDisplay.innerText = response.status; // show 201

        document.getElementById('addRentalForm').reset();
        document.getElementById('editRentalForm').reset();
      } else if (response.status === 409 || response.status === 400) {
        alert('This movie is not available for rent.');
      } else {
        alert('Failed to add new rental. Status: ' + response.status);
      }
    })
    .catch(error => {
      console.error('Error submitting form:', error);
      alert('Error connecting to the server.');
    });
}


async function editRental(event) {
  event.preventDefault();

  const rentalId = document.getElementById('editRentalId').value;

  const editedRental = {
    custName: document.getElementById('editCustName').value,
    movieId: document.getElementById('editMovieId').value,
    rentalDate: document.getElementById('editRentalDate').value,
    status: document.getElementById('editStatus').value
  };

  console.log("edit data " + rentalId + ":", editedRental);

  try {
    const res = await fetch(`http://localhost:8080/rentals/${rentalId}`, {
      method: 'PUT',
      headers: {
        'Content-Type': 'application/json',
      },
      body: JSON.stringify(editedRental)
    });

    if (res.ok) {
      alert('Rental updated!');
      fetchRentalInfo();
      fetchMovies();
      document.getElementById('editRentalForm').reset();
    } else if (res.status === 409) {
      alert('The movieId = ' + editedRental.movieId + ' you selected is currently unavailable.');
    } else {
      alert('Rental ' + rentalId + ' not found.');
    }
  } catch (error) {
    console.error('Error during editing rental', error);
  }

};



// When the DOM is loaded in memory, call the fetchStudentInfo() function
document.addEventListener("DOMContentLoaded", () => {
  fetchRentalInfo();
  fetchMovies();
});