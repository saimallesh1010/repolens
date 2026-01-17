// RepoLens popup script - handles dashboard display and backend API communication

// Initialize tab switching functionality
function initializeTabs() {
  const tabButtons = document.querySelectorAll('.tab-button');
  tabButtons.forEach(button => {
    button.addEventListener('click', () => {
      const tabId = button.getAttribute('data-tab');

      // Remove active class from all buttons and panels
      document.querySelectorAll('.tab-button').forEach(btn => btn.classList.remove('active'));
      document.querySelectorAll('.tab-panel').forEach(panel => panel.classList.remove('active'));

      // Add active class to clicked button and corresponding panel
      button.classList.add('active');
      document.getElementById(tabId).classList.add('active');
    });
  });
}

// Load repository information and trigger analysis when popup opens
document.addEventListener('DOMContentLoaded', () => {
  initializeTabs();

  chrome.storage.local.get("repoInfo", (data) => {
    if (data.repoInfo) {
      // Display the repository owner and name
      const repoNameElement = document.getElementById('repo-name');
      repoNameElement.textContent = `${data.repoInfo.owner}/${data.repoInfo.repo}`;

      // Trigger analysis request to backend
      analyzeRepository(data.repoInfo.owner, data.repoInfo.repo);
    } else {
      // No repository information available
      const repoNameElement = document.getElementById('repo-name');
      repoNameElement.textContent = 'No repository detected';
      showError('No repository information available');
    }
  });
});

// Send analysis request to backend API
function analyzeRepository(owner, repo) {
  showLoading();

  // Construct GitHub repository URL
  const repoUrl = `https://github.com/${owner}/${repo}`;

  fetch('http://localhost:8080/api/analyze', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    body: JSON.stringify({ owner, repo, repoUrl }),
  })
  .then(response => {
    if (!response.ok) {
      throw new Error(`HTTP error! status: ${response.status}`);
    }
    return response.json();
  })
  .then(data => {
    renderAnalysisResults(data);
  })
  .catch(error => {
    console.error('Analysis request failed:', error);
    showError('Failed to analyze repository. Make sure the backend is running on localhost:8080');
  });
}

// Show loading state in all tab panels
function showLoading() {
  const panels = ['overview', 'structure', 'contribute', 'prs'];
  panels.forEach(panelId => {
    const panel = document.getElementById(panelId);
    const title = panel.querySelector('h2').textContent;
    panel.innerHTML = '<h2>' + title + '</h2><p>Loading...</p>';
  });
}

// Show error message in all tab panels
function showError(message) {
  const panels = ['overview', 'structure', 'contribute', 'prs'];
  panels.forEach(panelId => {
    const panel = document.getElementById(panelId);
    const title = panel.querySelector('h2').textContent;
    panel.innerHTML = '<h2>' + title + '</h2><p class="error">' + message + '</p>';
  });
}

// Render analysis results from backend into the dashboard sections
function renderAnalysisResults(data) {
  if (!data || !data.repoInsight) {
    showError('Invalid analysis response');
    return;
  }

  const insight = data.repoInsight;

  // Render overview section with architecture type
  const overviewSection = document.getElementById('overview');
  overviewSection.innerHTML = '<h2>Overview</h2>';
  if (insight.architectureType) {
    overviewSection.innerHTML += '<p><strong>Architecture:</strong> ' + insight.architectureType + '</p>';
  }
  if (insight.detectedTechStack && insight.detectedTechStack.length > 0) {
    overviewSection.innerHTML += '<p><strong>Tech Stack:</strong></p><ul>';
    insight.detectedTechStack.forEach(tech => {
      overviewSection.innerHTML += '<li>' + tech + '</li>';
    });
    overviewSection.innerHTML += '</ul>';
  }

  // Render structure tab with class information
  const structureSection = document.getElementById('structure');
  structureSection.innerHTML = '<h2>Structure</h2>';
  if (data.repoGraph && data.repoGraph.classes && data.repoGraph.classes.length > 0) {
    structureSection.innerHTML += '<p>Found ' + data.repoGraph.classes.length + ' analyzed classes</p>';
  } else {
    structureSection.innerHTML += '<p>No class structure data available</p>';
  }

  // Render contribute tab with contribution opportunities as bullet points
  const contributeSection = document.getElementById('contribute');
  contributeSection.innerHTML = '<h2>Contribute</h2>';
  if (insight.contributionHints && insight.contributionHints.length > 0) {
    contributeSection.innerHTML += '<ul>';
    insight.contributionHints.forEach(hint => {
      contributeSection.innerHTML += '<li>' + hint.description + ' (' + hint.estimatedDifficulty + ')</li>';
    });
    contributeSection.innerHTML += '</ul>';
  } else {
    contributeSection.innerHTML += '<p>No contribution opportunities found</p>';
  }

  // Render PRs tab with PR suggestions
  const prsSection = document.getElementById('prs');
  prsSection.innerHTML = '<h2>PRs</h2>';
  if (insight.prSuggestions && insight.prSuggestions.length > 0) {
    prsSection.innerHTML += '<ul>';
    insight.prSuggestions.forEach(suggestion => {
      prsSection.innerHTML += '<li><strong>' + suggestion.title + '</strong> (' + suggestion.difficultyLevel + ')</li>';
    });
    prsSection.innerHTML += '</ul>';
  } else {
    prsSection.innerHTML += '<p>No PR suggestions available</p>';
  }
}
