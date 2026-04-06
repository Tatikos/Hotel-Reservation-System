var hostname = 'localhost';
var port = 8080;
//document.querySelector('#loginusername').value = 'dalves';
//document.querySelector('#loginpassword').value = 'secure';

function onLoadPersons() {
    removeAlert();
    // Set up our HTTP request
    const xhr = new XMLHttpRequest();
    // Setup our listener to process completed requests
    xhr.onreadystatechange = function () {
        // Only run if the request is complete
        if (xhr.readyState !== 4) return;
        // Process our return data
        if (xhr.status === 200) {
            // What to do when the request is successful
            const table = document.querySelector('#persons');
            const selector = document.querySelector('#personName');
            selector.innerHTML = '';
            let option = document.createElement('option');
            option.textContent = 'Select a person from the list';
            option.setAttribute('selected',true);
            selector.appendChild(option);

            // clear table
            table.innerHTML = '';
            clearPersons();

            const persons = JSON.parse(xhr.responseText);

            console.log(xhr.responseText);

            for(let i=0; i < persons.length; i++) {
                let row = document.createElement('tr');
                
                const object = persons[i];
                const column1 = document.createElement('td');
                column1.textContent=object.id;
                row.appendChild(column1);
                
                const column2 = document.createElement('td');
                column2.textContent=object.username;
                row.appendChild(column2);

                const column3 = document.createElement('td');
                column3.textContent=object.role.name;
                row.appendChild(column3);

                const column4 = document.createElement('td');
                column4.textContent=object.firstname;
                row.appendChild(column4);
                
                const column5 = document.createElement('td');
                column5.textContent=object.lastname;
                row.appendChild(column5);
                
                const column6 = document.createElement('td');
                column6.textContent=object.city;
                row.appendChild(column6);
                
                const column7 = document.createElement('td');
                column7.textContent=object.dateOfBirth;
                row.appendChild(column7);
                
                const column8 = document.createElement('td');
                const buttonedit = document.createElement('button');
                buttonedit.classList.add('btn', 'btn-warning', 'btn-sm');
                buttonedit.textContent = 'Edit';
                buttonedit.setAttribute('onclick','loadPerson('+ object.id +', true)');
                column8.appendChild(buttonedit);
                column8.appendChild(document.createTextNode(' '));
                const buttonremove = document.createElement('button');
                buttonremove.classList.add('btn', 'btn-danger', 'btn-sm');
                buttonremove.textContent = 'Remove';
                buttonremove.setAttribute('onclick','removePerson('+ object.id +')');
                column8.appendChild(buttonremove);
                row.appendChild(column8);

                table.appendChild(row);

                // add person list to reservations section
                let option = document.createElement('option');
                option.textContent = object.firstname + ' ' + object.lastname + ' [' + object.dateOfBirth + ']';
                option.value = object.id;
                
                selector.appendChild(option);
            }
            
        } else if (xhr.status === 204) {
            const table = document.querySelector('#persons');
            table.innerHTML = '';
            const selector = document.querySelector('#personName');
            selector.innerHTML = '';
            let option = document.createElement('option');
            option.textContent = 'Select a person from the list';
            option.setAttribute('selected',true);
            selector.appendChild(option);
            alert('Person table is empty!');
        } else if (xhr.status === 401) {
                alertElement.textContent = 'User Unauthorized (401)';
                alertElement.classList.remove('d-none');
        } else if (xhr.status === 403) {
                alertElement.textContent = 'Access to Resource Forbidden (403)';
                alertElement.classList.remove('d-none');
        }
        else {
            
            alert('Server error');
            // What to do when the request has failed
            console.log('error on onLoadPersons', xhr);
        }
    };
    // Create and send a GET request
    if (cityName !== '')
        xhr.open('GET', 'http://'+hostname+':'+port+'/api/persons?city='+cityName);
    else
        xhr.open('GET', 'http://'+hostname+':'+port+'/api/persons');
    let loginusername = document.querySelector('#loginusername').value;
    let loginpassword = document.querySelector('#loginpassword').value;
    let auth = btoa(loginusername+':'+loginpassword);
    xhr.setRequestHeader('Authorization', 'Basic '+auth);
    xhr.send();
}

function onLoadReservations() {
    removeAlert();
    onLoadPersons(); // to load the select element of persons in reservations tab
    // Set up our HTTP request
    const xhr = new XMLHttpRequest();
    // Setup our listener to process completed requests
    xhr.onreadystatechange = function () {
        // Only run if the request is complete
        if (xhr.readyState !== 4) return;
        // Process our return data
        if (xhr.status === 200) {
            // What to do when the request is successful
            const table = document.querySelector('#reservations');

            // clear table
            table.innerHTML = '';
            clearReservations();

            const reservations = JSON.parse(xhr.responseText);

            console.log(xhr.responseText);

            for(let i=0; i < reservations.length; i++) {
                let row = document.createElement('tr');
                
                const object = reservations[i];
                const column1 = document.createElement('td');
                column1.textContent=object.id;
                row.appendChild(column1);
                
                const column2 = document.createElement('td');
                column2.textContent = object.person.firstname + ' ' + object.person.lastname;
                row.appendChild(column2);

                const column3 = document.createElement('td');
                column3.textContent=object.startDate;
                row.appendChild(column3);
                
                const column4 = document.createElement('td');
                column4.textContent=object.endDate;
                row.appendChild(column4);
                
                const column5 = document.createElement('td');
                column5.textContent=object.valid;
                row.appendChild(column5);
                
                const column6 = document.createElement('td');
                const buttonedit = document.createElement('button');
                buttonedit.classList.add('btn', 'btn-warning', 'btn-sm');
                buttonedit.textContent = 'Edit';
                buttonedit.setAttribute('onclick','loadReservation('+ object.id +')');
                column6.appendChild(buttonedit);
                column6.appendChild(document.createTextNode(' '));
                const buttonremove = document.createElement('button');
                buttonremove.classList.add('btn', 'btn-danger', 'btn-sm');
                buttonremove.textContent = 'Remove';
                buttonremove.setAttribute('onclick','removeReservation('+ object.id +')');
                column6.appendChild(buttonremove);
                row.appendChild(column6);

                table.appendChild(row);
            }
            
        } else if (xhr.status === 204) {
            const table = document.querySelector('#reservations');
            table.innerHTML = '';
            alert('Reservation table is empty!');
        } else if (xhr.status === 401) {
                alertElement.textContent = 'User Unauthorized (401)';
                alertElement.classList.remove('d-none');
        } else if (xhr.status === 403) {
                alertElement.textContent = 'Access to Resource Forbidden (403)';
                alertElement.classList.remove('d-none');
        }
        else {
            alert('Server error');
            // What to do when the request has failed
            console.log('error', xhr);
        }
    };
    // Create and send a GET request
    let url = 'http://'+hostname+':'+port+'/api/reservations';
    let first = false;
    if (startDate !== '') {
        url = url + '?startDate='+startDate;
        first = true;
    }
    if (endDate !== '') {
        if(first === false)
            url = url + '?';
        else
            url = url + '&';
        first = true;
        url = url + 'endDate='+endDate;
    }
    if (valid !== null) {
        if(first === false)
            url = url + '?';
        else
            url = url + '&';
        first = true;
        url = url + 'valid='+valid;
    }
    console.log(url);
    xhr.open('GET', url);
    let loginusername = document.querySelector('#loginusername').value;
    let loginpassword = document.querySelector('#loginpassword').value;
    let auth = btoa(loginusername+':'+loginpassword);
    xhr.setRequestHeader('Authorization', 'Basic '+auth);
    xhr.send();
}

window.onload = onLoadPersons;

function onInsertPerson() {
    if(!isDataValidatedPerson())
        return;
    const xhr = new XMLHttpRequest();
    xhr.onreadystatechange = function () {
        if (xhr.readyState !== 4) return;
        if (xhr.status === 200 || xhr.status === 201) {
            removeAlert();
            //console.log(JSON.parse(xhr.responseText));
            onLoadPersons();
        } else {
            if (xhr.status === 401) {
                alertElement.textContent = 'User Unauthorized (401)';
                alertElement.classList.remove('d-none');
            }
            else if (xhr.status === 403) {
                alertElement.textContent = 'Access to Resource Forbidden (403)';
                alertElement.classList.remove('d-none');
            }
        }
    };
    xhr.open('POST', 'http://'+hostname+':'+port+'/api/persons/roleid/'+document.querySelector('#role').selectedIndex);
    xhr.setRequestHeader('Content-Type', 'application/json;charset=UTF-8');
    const person = {};
    person.username = document.querySelector('#username').value;
    person.password = document.querySelector('#password').value;
    person.firstname = document.querySelector('#firstname').value;
    person.lastname = document.querySelector('#lastname').value;
    person.city = document.querySelector('#city').value;
    person.dateOfBirth = document.querySelector('#dateOfBirth').value;
    const json = JSON.stringify(person);
    console.log(json);
    xhr.send(json);
}

function onInsertReservation() {
    //if(!isDataValidatedReservation())
    //    return;
    const xhr = new XMLHttpRequest();
    xhr.onreadystatechange = function () {
        if (xhr.readyState !== 4) return;
        if (xhr.status === 200 || xhr.status === 201) {
            removeAlert();
            //console.log(JSON.parse(xhr.responseText));
            onLoadReservations();
        } else {
            if (xhr.status === 401) {
                alertElement.textContent = 'User Unauthorized (401)';
                alertElement.classList.remove('d-none');
            }
            else if (xhr.status === 403) {
                alertElement.textContent = 'Access to Resource Forbidden (403)';
                alertElement.classList.remove('d-none');
            }
        }
    };
    xhr.open('POST', 'http://'+hostname+':'+port+'/api/reservations/persons/'+document.querySelector('#personId').value);
    xhr.setRequestHeader('Content-Type', 'application/json;charset=UTF-8');
    let loginusername = document.querySelector('#loginusername').value;
    let loginpassword = document.querySelector('#loginpassword').value;
    let auth = btoa(loginusername+':'+loginpassword);
    xhr.setRequestHeader('Authorization', 'Basic '+auth);
    const reservation = {};
    reservation.startDate = document.querySelector('#startDate').value;
    reservation.endDate = document.querySelector('#endDate').value;
    reservation.valid = document.querySelector('#valid').checked;
    const json = JSON.stringify(reservation);
    console.log(json);
    xhr.send(json);
}

function removePerson(id) {
    const xhr = new XMLHttpRequest();
    xhr.onreadystatechange = function () {
        if (xhr.readyState !== 4) return;
        if (xhr.status === 200 || xhr.status === 202 || xhr.status === 204) {
            removeAlert();
            //console.log(JSON.parse(xhr.responseText));
            onLoadPersons();
        } else {
            if (xhr.status === 401) {
                alertElement.textContent = 'User Unauthorized (401)';
                alertElement.classList.remove('d-none');
            }
            else if (xhr.status === 403) {
                alertElement.textContent = 'Access to Resource Forbidden (403)';
                alertElement.classList.remove('d-none');
            }
        }
    };
    xhr.open('DELETE', 'http://'+hostname+':'+port+'/api/persons/'+id);
    let loginusername = document.querySelector('#loginusername').value;
    let loginpassword = document.querySelector('#loginpassword').value;
    let auth = btoa(loginusername+':'+loginpassword);
    xhr.setRequestHeader('Authorization', 'Basic '+auth);
    xhr.send();
}

function removeReservation(id) {
    const xhr = new XMLHttpRequest();
    xhr.onreadystatechange = function () {
        if (xhr.readyState !== 4) return;
        if (xhr.status === 200 || xhr.status === 202 || xhr.status === 204) {
            removeAlert();
            //console.log(JSON.parse(xhr.responseText));
            onLoadReservations();
        } else {
            if (xhr.status === 401) {
                alertElement.textContent = 'User Unauthorized (401)';
                alertElement.classList.remove('d-none');
            }
            else if (xhr.status === 403) {
                alertElement.textContent = 'Access to Resource Forbidden (403)';
                alertElement.classList.remove('d-none');
            }
        }
    };
    xhr.open('DELETE', 'http://'+hostname+':'+port+'/api/reservations/'+id);
    let loginusername = document.querySelector('#loginusername').value;
    let loginpassword = document.querySelector('#loginpassword').value;
    let auth = btoa(loginusername+':'+loginpassword);
    xhr.setRequestHeader('Authorization', 'Basic '+auth);
    xhr.send();
}

function onDeleteAllPersons() {
    const xhr = new XMLHttpRequest();
    xhr.onreadystatechange = function () {
        if (xhr.readyState !== 4) return;
        if (xhr.status === 200 || xhr.status === 202 || xhr.status === 204) {
            removeAlert();
            //console.log(JSON.parse(xhr.responseText));
            onLoadPersons();
        } else {
            if (xhr.status === 401) {
                alertElement.textContent = 'User Unauthorized (401)';
                alertElement.classList.remove('d-none');
            }
            else if (xhr.status === 403) {
                alertElement.textContent = 'Access to Resource Forbidden (403)';
                alertElement.classList.remove('d-none');
            }
        }
    };
    xhr.open('DELETE', 'http://'+hostname+':'+port+'/api/persons');
    let loginusername = document.querySelector('#loginusername').value;
    let loginpassword = document.querySelector('#loginpassword').value;
    let auth = btoa(loginusername+':'+loginpassword);
    xhr.setRequestHeader('Authorization', 'Basic '+auth);
    xhr.send();
}

function onDeleteAllReservations() {
    const xhr = new XMLHttpRequest();
    xhr.onreadystatechange = function () {
        if (xhr.readyState !== 4) return;
        if (xhr.status === 200 || xhr.status === 202 || xhr.status === 204) {
            removeAlert();
            //console.log(JSON.parse(xhr.responseText));
            onLoadReservations();
        } else {
            if (xhr.status === 401) {
                alertElement.textContent = 'User Unauthorized (401)';
                alertElement.classList.remove('d-none');
            }
            else if (xhr.status === 403) {
                alertElement.textContent = 'Access to Resource Forbidden (403)';
                alertElement.classList.remove('d-none');
            }
        }
    };
    xhr.open('DELETE', 'http://'+hostname+':'+port+'/api/reservations');
    let loginusername = document.querySelector('#loginusername').value;
    let loginpassword = document.querySelector('#loginpassword').value;
    let auth = btoa(loginusername+':'+loginpassword);
    xhr.setRequestHeader('Authorization', 'Basic '+auth);
    xhr.send();
}

function onEditPerson() {
    if(!isDataValidatedPerson())
        return;
    const xhr = new XMLHttpRequest();
    xhr.onreadystatechange = function () {
        if (xhr.readyState !== 4) return;
        if (xhr.status === 200) {
            removeAlert();
            //console.log(JSON.parse(xhr.responseText));
            clearPersons();
            onLoadPersons();
        } else {
            if (xhr.status === 401) {
                alertElement.textContent = 'User Unauthorized (401)';
                alertElement.classList.remove('d-none');
            }
            else if (xhr.status === 403) {
                alertElement.textContent = 'Access to Resource Forbidden (403)';
                alertElement.classList.remove('d-none');
            }
        }
    };
    let id = document.querySelector('#id').value;
    xhr.open('PUT', 'http://'+hostname+':'+port+'/api/persons/'+id+'/roleid/'+document.querySelector('#role').selectedIndex);
    xhr.setRequestHeader('Content-Type', 'application/json;charset=UTF-8');
    let loginusername = document.querySelector('#loginusername').value;
    let loginpassword = document.querySelector('#loginpassword').value;
    let auth = btoa(loginusername+':'+loginpassword);
    xhr.setRequestHeader('Authorization', 'Basic '+auth);
    const person = {};
    person.id = id;
    person.username = document.querySelector('#username').value;
    person.password = document.querySelector('#password').value;
    person.firstname = document.querySelector('#firstname').value;
    person.lastname = document.querySelector('#lastname').value;
    person.city = document.querySelector('#city').value;
    person.dateOfBirth = document.querySelector('#dateOfBirth').value;
    const json = JSON.stringify(person);
    console.log(json);
    xhr.send(json);
}

function onEditReservation() {
    //if(!isDataValidatedReservation())
    //    return;
    const xhr = new XMLHttpRequest();
    xhr.onreadystatechange = function () {
        if (xhr.readyState !== 4) return;
        if (xhr.status === 200) {
            removeAlert();
            console.log(JSON.parse(xhr.responseText));
            clearReservations();
            onLoadReservations();
        } else {
            if (xhr.status === 401) {
                alertElement.textContent = 'User Unauthorized (401)';
                alertElement.classList.remove('d-none');
            }
            else if (xhr.status === 403) {
                alertElement.textContent = 'Access to Resource Forbidden (403)';
                alertElement.classList.remove('d-none');
            }
        }
    };
    let reservationId = document.querySelector('#reservationId').value;
    //let employeeId = document.querySelector('#employeeId').value;
    xhr.open('PUT', 'http://'+hostname+':'+port+'/api/reservations/'+reservationId);
    xhr.setRequestHeader('Content-Type', 'application/json;charset=UTF-8');
    let loginusername = document.querySelector('#loginusername').value;
    let loginpassword = document.querySelector('#loginpassword').value;
    let auth = btoa(loginusername+':'+loginpassword);
    xhr.setRequestHeader('Authorization', 'Basic '+auth);
    const reservation = {};
    reservation.id = reservationId;
    reservation.startDate = document.querySelector('#startDate').value;
    reservation.endDate = document.querySelector('#endDate').value;
    reservation.valid = document.querySelector('#valid').checked;
    const json = JSON.stringify(reservation);
    console.log(json);
    xhr.send(json);
}

function removeAlert() {
    if(!alertElement.classList.contains('d-none'))
        alertElement.classList.add('d-none');
}

function loadPerson(id) {
    const xhr = new XMLHttpRequest();
    xhr.onreadystatechange = function () {
        if (xhr.readyState !== 4) return;
        if (xhr.status === 200) {
            let person = JSON.parse(xhr.responseText);
            document.querySelector('#id').value = person.id;
            document.querySelector('#username').value = person.username;
            document.querySelector('#role').selectedIndex = person.role.id;
            document.querySelector('#firstname').value = person.firstname;
            document.querySelector('#lastname').value = person.lastname;
            document.querySelector('#city').value = person.city;
            document.querySelector('#dateOfBirth').value = person.dateOfBirth;
            insertBtn.classList.add('d-none');
            editBtn.classList.remove('d-none');
            cancelBtn.classList.remove('d-none');
        } else {
            console.log('error', xhr);
        }
    };
    xhr.open('GET', 'http://'+hostname+':'+port+'/api/persons/'+id);
    let loginusername = document.querySelector('#loginusername').value;
    let loginpassword = document.querySelector('#loginpassword').value;
    let auth = btoa(loginusername+':'+loginpassword);
    xhr.setRequestHeader('Authorization', 'Basic '+auth);
    xhr.send();
}

function loadReservation(id) {
    const xhr = new XMLHttpRequest();
    xhr.onreadystatechange = function () {
        if (xhr.readyState !== 4) return;
        if (xhr.status === 200) {
            let reservation = JSON.parse(xhr.responseText);
            document.querySelector('#reservationId').value = reservation.id;
            document.querySelector('#personId').value = reservation.person.id;
            document.querySelector('#personName').value = reservation.person.id;
            document.querySelector('#personName').setAttribute('disabled', true);
            document.querySelector('#startDate').value = reservation.startDate;
            document.querySelector('#endDate').value = reservation.endDate;
            document.querySelector('#valid').checked = reservation.valid;
            insertBtn2.classList.add('d-none');
            editBtn2.classList.remove('d-none');
            cancelBtn2.classList.remove('d-none');
        } else {
            console.log('error', xhr);
        }
    };
    xhr.open('GET', 'http://'+hostname+':'+port+'/api/reservations/'+id);
    let loginusername = document.querySelector('#loginusername').value;
    let loginpassword = document.querySelector('#loginpassword').value;
    let auth = btoa(loginusername+':'+loginpassword);
    xhr.setRequestHeader('Authorization', 'Basic '+auth);
    xhr.send();
}

function isDataValidatedPerson() {
    let flag = true;
    if(document.querySelector('#username').value=='') {
        document.querySelector('#usernameMissing').textContent='Username missing';
        flag = false;
    }
    else {
        document.querySelector('#usernameMissing').textContent='';
    }
    if(document.querySelector('#password').value=='') {
        document.querySelector('#passwordMissing').textContent='Password missing';
        flag = false;
    }
    else {
        document.querySelector('#passwordMissing').textContent='';
    }
    if(document.querySelector('#firstname').value=='') {
        document.querySelector('#firstnameMissing').textContent='Firstname missing';
        flag = false;
    }
    else {
        document.querySelector('#firstnameMissing').textContent='';
    }
    if(document.querySelector('#lastname').value=='') {
        document.querySelector('#lastnameMissing').textContent='Lastname missing';
        flag = false;
    }
    else {
        document.querySelector('#lastnameMissing').textContent='';
    }
    if(document.querySelector('#city').value=='') {
        document.querySelector('#cityMissing').textContent='City missing';
        flag = false;
    }
    else {
        document.querySelector('#cityMissing').textContent='';
    }
    if(document.querySelector('#dateOfBirth').value=='') {
        document.querySelector('#dateOfBirthMissing').textContent='Date of birth missing';
        flag = false;
    }
    else {
        document.querySelector('#dateOfBirthMissing').textContent='';
    }
    return flag;
}

function personByCity() {
    cityName = document.querySelector('#citySearch').value;
    onLoadPersons();
}

function reservationBySearch() {
    startDate = document.querySelector('#startDateSearch').value;
    endDate = document.querySelector('#endDateSearch').value;
    onLoadReservations();
}

function clearPersons() {
    document.querySelector('#id').value = '';
    document.querySelector('#username').value = '';
    document.querySelector('#role').selectedIndex=0;
    document.querySelector('#password').value = '';
    document.querySelector('#firstname').value = '';
    document.querySelector('#lastname').value = '';
    document.querySelector('#city').value = '';
    document.querySelector('#dateOfBirth').value = '';
    
    insertBtn.classList.remove('d-none');
    editBtn.classList.add('d-none');
    cancelBtn.classList.add('d-none');

    alertElement.classList.add('d-none');
}

function clearReservations() {
    document.querySelector('#reservationId').value = '';
    document.querySelector('#personId').value = '';
    document.querySelector('#personName').selectedIndex = 0;
    document.querySelector('#personName').removeAttribute('disabled');
    document.querySelector('#startDate').value = '';
    document.querySelector('#endDate').value = '';
    document.querySelector('#valid').checked = false;
    
    insertBtn2.classList.remove('d-none');
    editBtn2.classList.add('d-none');
    cancelBtn2.classList.add('d-none');

    alertElement.classList.add('d-none');
}

var retrieveAllPersonsBtn = document.querySelector('#retrieveAllPersons');
retrieveAllPersonsBtn.addEventListener('click', onLoadPersons);

var retrieveAllReservationsBtn = document.querySelector('#retrieveAllReservations');
retrieveAllReservationsBtn.addEventListener('click', onLoadReservations);

var alertElement = document.querySelector('#alert');
var insertBtn = document.querySelector('#insertPerson');
insertBtn.addEventListener('click', onInsertPerson);
var editBtn = document.querySelector('#editPerson');
editBtn.addEventListener('click', onEditPerson);
var cancelBtn = document.querySelector('#cancel');
cancelBtn.addEventListener('click', clearPersons);
var deleteAllBtn = document.querySelector('#deleteAllPersons');
deleteAllBtn.addEventListener('click', onDeleteAllPersons);

var reservationsTab = document.querySelector('#ex1-tab-2');
reservationsTab.addEventListener('click', onLoadReservations);

var insertBtn2 = document.querySelector('#insertReservation');
insertBtn2.addEventListener('click', onInsertReservation);
var editBtn2 = document.querySelector('#editReservation');
editBtn2.addEventListener('click', onEditReservation);
var cancelBtn2 = document.querySelector('#cancel2');
cancelBtn2.addEventListener('click', clearReservations);
var deleteAllBtn2 = document.querySelector('#deleteAllReservations');
deleteAllBtn2.addEventListener('click', onDeleteAllReservations);

var citySearch = document.querySelector('#citySearch');
citySearch.addEventListener('keyup', personByCity);
var cityName = '';

var startDateSearch = document.querySelector('#startDateSearch');
startDateSearch.addEventListener('change', reservationBySearch);
var endDateSearch = document.querySelector('#endDateSearch');
endDateSearch.addEventListener('change', reservationBySearch);
var startDate = '';
var endDate = '';
var valid = null; // neither true nor false

var personNameSelector = document.querySelector('#personName');
personNameSelector.addEventListener('change', function() {
    const index = this.selectedIndex;
    document.querySelector('#personId').value = this.options[index].value;
});


function threeStateToggle(value) {
    value = parseInt(value, 10); // Convert to an integer
    const item = document.querySelector('#custom-toggle');
    if (value === 1) {
        item.classList.remove('tgl-off', 'tgl-def');
        item.classList.add('tgl-on');
        valid = true;
    } else if (value === 2) {
        item.classList.remove('tgl-on', 'tgl-off');
        item.classList.add('tgl-def');
        valid = null;
    } else if (value === 3) {
        item.classList.remove('tgl-def', 'tgl-on');
        item.classList.add('tgl-off');
        valid = false;
    }
    reservationBySearch();
}