/*
Why fetch() does not reject on a 404 response by itself:
The Fetch API only rejects its returned Promise on network failures (such as DNS failure,
offline status, or CORS/connection abort). An HTTP 404 is still a valid HTTP response
received from the server, so fetch() resolves with a Response object where res.ok is false
and res.status is 404. You must check res.ok manually and throw an Error to trigger .catch().
*/

const postIdInput = document.getElementById("postIdInput");
const fetchPostBtn = document.getElementById("fetchPostBtn");
const outputDiv = document.getElementById("output");

function getPost(id) {
  outputDiv.textContent = "Loading...";

  return fetch(`https://jsonplaceholder.typicode.com/posts/${id}`)
    .then((res) => {
      if (!res.ok) {
        throw new Error(`Request failed with status ${res.status}`);
      }
      return res.json();
    })
    .then((post) => {
      console.log("Post data:", post);
      outputDiv.textContent = "";

      const titleEl = document.createElement("h3");
      titleEl.textContent = post.title;

      const bodyEl = document.createElement("p");
      bodyEl.textContent = post.body;

      outputDiv.append(titleEl, bodyEl);
    })
    .catch((err) => {
      console.error("Error fetching post:", err.message);
      if (err.message.includes("404")) {
        outputDiv.textContent = "Post not found (404)";
      } else {
        outputDiv.textContent = `Error: ${err.message}`;
      }
    });
}

fetchPostBtn.addEventListener("click", () => {
  const id = postIdInput.value.trim();
  if (!id) {
    outputDiv.textContent = "Please enter a post ID.";
    return;
  }
  getPost(id);
});