// RepoLens content script - extracts repository information from GitHub pages

// Check if we're on a GitHub repository page
if (window.location.hostname === 'github.com') {
  // Extract repository information from the URL path
  // GitHub URLs follow the pattern: https://github.com/owner/repo
  const path = window.location.pathname;
  const pathParts = path.split('/').filter(part => part.length > 0);

  // Check if we have at least owner and repo in the path
  if (pathParts.length >= 2) {
    const owner = pathParts[0];
    const repo = pathParts[1];

    // Store the repository information in Chrome storage for the popup to access
    chrome.storage.local.set({
      repoInfo: {
        owner: owner,
        repo: repo
      }
    });
  }
}
