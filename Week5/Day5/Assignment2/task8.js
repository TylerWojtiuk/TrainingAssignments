const newPost = {
  title: "Learning Fetch POST",
  body: "Sending JSON payload to JSONPlaceholder.",
  userId: 1
};

fetch("https://jsonplaceholder.typicode.com/posts", {
  method: "POST",
  headers: {
    "Content-Type": "application/json"
  },
  body: JSON.stringify(newPost)
})
  .then((res) => {
    // Print HTTP status code returned by the server
    console.log("res.status:", res.status);
    if (!res.ok) {
      throw new Error(`POST failed with status ${res.status}`);
    }
    return res.json();
  })
  .then((createdPost) => {
    console.log("Returned JSON:", createdPost);
    console.log("Assigned new post ID:", createdPost.id);
  })
  .catch((err) => {
    console.error("Error creating post:", err.message);
  });

/*
Meaning of status code 201:
JSONPlaceholder responds with HTTP 201 (Created), which indicates that the request
succeeded and resulted in a new resource being created on the server (mocked with id: 101).
*/