document.addEventListener('DOMContentLoaded', function () {
  var links = document.querySelectorAll('a[href^="#"]');
  for (var i = 0; i < links.length; i++) {
    links[i].addEventListener('click', function (e) {
      var target = document.querySelector(this.getAttribute('href'));
      if (target) {
        e.preventDefault();
        target.scrollIntoView({ behavior: 'smooth' });
      }
    });
  }
  var reg = document.getElementById('registerBtn');
  if (reg) {
    reg.addEventListener('click', function (e) {
      e.preventDefault();
      var name = prompt('Your Name');
      if (!name) return;
      var college = prompt('College (optional)') || '';
      var event = prompt('Event (Workshops | CTF | PPT | Fun Games)');
      if (!event) return;
      var contact = prompt('Contact (email/phone)') || '';
      var payload = { name: name, college: college, event: event, contact: contact };
      fetch('http://localhost:8080/api/register', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(payload)
      }).then(function (r) { return r.json(); })
        .then(function (res) {
          alert('Registered successfully');
        }).catch(function (err) {
          alert('Registration failed. Please try again later.');
          console.error(err);
        });
    });
  }
});

//  branch demo
(function () {
  function decode(b64) { return atob(b64); }
  var num = parseInt(decode("NTE1MA=="), 10);
  if (num > 0) {
    console.log(decode("QlJBTkNIe0lST05fTUFOfQ=="));
  } else if (num < 0) {
    console.log(decode("QlJBTkNIe1NQSURFUl9NQU59"));
  } else if (num === 0) {
    console.log(decode("QlJBTkNIe0JBVF9NQU59"));
  } else {
    console.log(decode("QlJBTkNIe0hJUF9IT1B9"));
  }
}());

/* MATRIX CYBER EFFECT */

const canvas = document.getElementById("matrix");
const ctx = canvas.getContext("2d");

canvas.height = window.innerHeight;
canvas.width = window.innerWidth;

const letters = "01ABCDEFGHIJKLMNOPQRSTUVWXYZ@#$%^&*";
const fontSize = 14;
const columns = canvas.width / fontSize;

const drops = [];

for(let x = 0; x < columns; x++){
drops[x] = 1;
}

function draw(){

ctx.fillStyle = "rgba(0,0,0,0.05)";
ctx.fillRect(0,0,canvas.width,canvas.height);

ctx.fillStyle = "#00ff88";
ctx.font = fontSize + "px monospace";

for(let i = 0; i < drops.length; i++){

const text = letters.charAt(
Math.floor(Math.random()*letters.length)
);

ctx.fillText(text,i*fontSize,drops[i]*fontSize);

if(drops[i]*fontSize > canvas.height && Math.random() > 0.975){
drops[i] = 0;
}

drops[i]++;

}

}

setInterval(draw,33);

