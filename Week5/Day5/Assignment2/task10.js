const userIdInput = document.getElementById("userIdInput");
const dashboardBtn = document.getElementById("dashboardBtn");
const dashboardDiv = document.getElementById("dashboard");

async function fetchJsonChecked(url) {
  const res = await fetch(url);
  if (!res.ok) {
    throw new Error(`HTTP ${res.status} for ${url}`);
  }
  return res.json();
}

async function showDashboard(userId) {
  dashboardDiv.textContent = "Loading dashboard...";

  const base = "https://jsonplaceholder.typicode.com";
  const userUrl = `${base}/users/${userId}`;
  const postsUrl = `${base}/posts?userId=${userId}`;
  const todosUrl = `${base}/todos?userId=${userId}`;

  try {
    // Measure parallel execution using Promise.all
    console.time("Promise.all (3 requests)");
    const [user, posts, todos] = await Promise.all([
      fetchJsonChecked(userUrl),
      fetchJsonChecked(postsUrl),
      fetchJsonChecked(todosUrl)
    ]);
    console.timeEnd("Promise.all (3 requests)");

    // Measure sequential execution for timing comparison
    console.time("Sequential awaits (3 requests)");
    await fetchJsonChecked(userUrl);
    await fetchJsonChecked(postsUrl);
    await fetchJsonChecked(todosUrl);
    console.timeEnd("Sequential awaits (3 requests)");

    const completedTodos = todos.filter((todo) => todo.completed);
    const firstThreePosts = posts.slice(0, 3);

    dashboardDiv.textContent = "";

    const userHeading = document.createElement("h2");
    userHeading.textContent = `${user.name} — ${user.company.name}`;

    const postCountEl = document.createElement("p");
    postCountEl.textContent = `Total Posts: ${posts.length}`;

    const postList = document.createElement("ul");
    firstThreePosts.forEach((post) => {
      const li = document.createElement("li");
      li.textContent = post.title;
      postList.appendChild(li);
    });

    const todoSummaryEl = document.createElement("p");
    todoSummaryEl.textContent = `Todos: ${completedTodos.length} of ${todos.length} completed`;

    dashboardDiv.append(userHeading, postCountEl, postList, todoSummaryEl);
  } catch (err) {
    console.error("Dashboard error:", err.message);
    dashboardDiv.textContent = `Unable to load dashboard: ${err.message}`;
  }
}

dashboardBtn.addEventListener("click", () => {
  const id = Number(userIdInput.value);
  if (!Number.isInteger(id) || id < 1 || id > 10) {
    dashboardDiv.textContent = "Please enter a valid user ID between 1 and 10.";
    return;
  }
  showDashboard(id);
});

/*
Timing comparison note (Promise.all vs. sequential awaits):
Promise.all starts all three network requests concurrently, so total wait time is roughly
governed by the single slowest request (~1x latency). Three sequential awaits wait for each
request to finish before starting the next, taking roughly ~3x as long in total.
*/