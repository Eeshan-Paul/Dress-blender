document.addEventListener('DOMContentLoaded', () => {
    const jobIdElement = document.getElementById('jobId');
    if (!jobIdElement) return;

    const jobId = jobIdElement.value;
    const processingState = document.getElementById('processingState');
    const completedState = document.getElementById('completedState');
    const errorState = document.getElementById('errorState');
    
    const statusText = document.getElementById('statusText');
    const resultImage = document.getElementById('resultImage');
    const downloadBtn = document.getElementById('downloadBtn');
    const errorMessage = document.getElementById('errorMessage');

    let pollInterval;
    let attempts = 0;
    const MAX_ATTEMPTS = 120; // 6 minutes at 3s intervals

    function pollStatus() {
        attempts++;
        if (attempts > MAX_ATTEMPTS) {
            clearInterval(pollInterval);
            showError("Request timed out. Please try again.");
            return;
        }

        fetch(`/tryon/api/status/${jobId}`)
            .then(response => {
                if (!response.ok) throw new Error('Network response was not ok');
                return response.json();
            })
            .then(data => {
                const status = data.status;
                
                if (status === 'PENDING') {
                    statusText.textContent = 'QUEUED IN SYSTEM...';
                } else if (status === 'PROCESSING') {
                    statusText.textContent = 'AI GENERATING IMAGE...';
                } else if (status === 'COMPLETED') {
                    clearInterval(pollInterval);
                    showSuccess(data.resultUrl);
                } else if (status === 'FAILED') {
                    clearInterval(pollInterval);
                    showError(data.errorMessage || "The AI encountered an issue processing your image.");
                }
            })
            .catch(error => {
                console.error("Error polling status:", error);
                // Don't stop polling on single network error, might be transient
            });
    }

    function showSuccess(imageUrl) {
        // Pre-load image to avoid pop-in
        const img = new Image();
        img.onload = () => {
            resultImage.src = imageUrl;
            downloadBtn.href = imageUrl;
            
            processingState.style.display = 'none';
            completedState.style.display = 'block';
            
            // Add a small animation class
            resultImage.style.animation = 'fadeIn 0.5s ease-in-out';
            
            showToast("Virtual Try-On completed successfully!", "success");
        };
        img.src = imageUrl;
    }

    function showError(msg) {
        processingState.style.display = 'none';
        errorMessage.textContent = msg;
        errorState.style.display = 'block';
        showToast("Processing failed.", "error");
    }

    // Start polling immediately, then every 3 seconds
    pollStatus();
    pollInterval = setInterval(pollStatus, 3000);
});
