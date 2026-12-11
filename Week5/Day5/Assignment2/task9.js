const postIdInput = document.getElementById("postIdInput");
const fetchPostBtn = document.getElementById("fetchPostBtn");
const loadSeqBtn = document.getElementById("loadSeqBtn");
const loadingMsg = document.getElementById("loadingMsg");
const outputDiv = document.getElementById("output");

async function getPostAsync(id) {
  loadingMsg.style.display = "block";
  outputDiv.textContent = "";

  try {
    const res = await fetch(`https://jsonplaceholder.typicode.com/posts/${id}`);
    if (!res.ok) {
      throw new Error(`Request failed with status ${res.status}`);
    }

    const post = await res.json();
    console.log("Fetched post:", post);

    const titleEl = document.createElement("h3");
    titleEl.textContent = post.title;

    const bodyEl = document.createElement("p");
    bodyEl.textContent = post.body;

    outputDiv.append(titleEl, bodyEl);
  } catch (err) {
    console.error("Error in getPostAsync:", err.message);
    if (err.message.includes("404")) {
      outputDiv.textContent = "Post not found (404)";
    } else {
      outputDiv.textContent = `Error: ${err.message}`;
    }
  } finally {
    // Always hide the loading indicator once the request finishes
    loadingMsg.style.display = "none";
  }
}

async function loadPostsSequentially() {
  const ids = [1, 2, 3];
  console.log("Loading posts 1, 2, and 3 one after another...");

  try {
    for (const id of ids) {
      const res = await fetch(`https://jsonplaceholder.typicode.com/posts/${id}`);
      if (!res.ok) {
        throw new Error(`Failed to load post ${id} (status ${res.status})`);
      }
      const post = await res.json();
      console.log(`Post ${id} title:`, post.title);
    }
  } catch (err) {
    console.error("Sequential load error:", err.message);
  }
}

fetchPostBtn.addEventListener("click", () => {
  const id = postIdInput.value.trim();
  if (!id) {
    outputDiv.textContent = "Please enter a post ID.";
    return;
  }
  getPostAsync(id);
});

loadSeqBtn.addEventListener("click", loadPostsSequentially);