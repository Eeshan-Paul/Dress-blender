document.addEventListener('DOMContentLoaded', () => {
    const dropZone = document.getElementById('dropZone');
    const fileInput = document.getElementById('fileInput');
    const imagePreview = document.getElementById('imagePreview');
    const uploadContent = document.getElementById('uploadContent');
    const submitBtn = document.getElementById('submitBtn');
    const qualityWarning = document.getElementById('qualityWarning');
    const resText = document.getElementById('resText');
    const garmentUploadForm = document.getElementById('garmentUploadForm');

    if (!dropZone || !fileInput) return;

    // Handle Drag & Drop
    ['dragenter', 'dragover', 'dragleave', 'drop'].forEach(eventName => {
        dropZone.addEventListener(eventName, preventDefaults, false);
    });

    function preventDefaults(e) {
        e.preventDefault();
        e.stopPropagation();
    }

    ['dragenter', 'dragover'].forEach(eventName => {
        dropZone.addEventListener(eventName, () => dropZone.classList.add('dragover'), false);
    });

    ['dragleave', 'drop'].forEach(eventName => {
        dropZone.addEventListener(eventName, () => dropZone.classList.remove('dragover'), false);
    });

    dropZone.addEventListener('drop', (e) => {
        const dt = e.dataTransfer;
        const files = dt.files;
        if (files.length > 0) {
            fileInput.files = files;
            handleFileSelect(files[0]);
        }
    });

    fileInput.addEventListener('change', function() {
        if (this.files && this.files[0]) {
            handleFileSelect(this.files[0]);
        }
    });

    function handleFileSelect(file) {
        if (!file.type.startsWith('image/')) {
            showToast('Please select an image file (JPG or PNG).', 'error');
            fileInput.value = '';
            return;
        }

        const reader = new FileReader();
        reader.onload = (e) => {
            imagePreview.src = e.target.result;
            imagePreview.style.display = 'block';
            uploadContent.style.display = 'none';
            
            // Check image quality using Canvas API
            checkImageQuality(e.target.result);
        };
        reader.readAsDataURL(file);
    }

    function checkImageQuality(dataUrl) {
        const img = new Image();
        img.onload = function() {
            const width = this.naturalWidth;
            const height = this.naturalHeight;
            
            if (width < 512 || height < 512) {
                resText.textContent = `${width}x${height}`;
                qualityWarning.style.display = 'flex';
                // Trigger reflow for transition
                void qualityWarning.offsetWidth;
                qualityWarning.style.opacity = '1';
                showToast(`Low resolution detected (${width}x${height}). Minimum recommended is 512x512.`, 'warning');
            } else {
                qualityWarning.style.display = 'none';
                qualityWarning.style.opacity = '0';
            }
        };
        img.src = dataUrl;
    }
    
    // Auto-submit profile form when file selected
    const profileUploadForm = document.getElementById('profileUploadForm');
    const profileUploadInput = document.getElementById('profileUpload');
    if (profileUploadForm && profileUploadInput) {
        profileUploadInput.addEventListener('change', function() {
            if (this.files && this.files[0]) {
                const file = this.files[0];
                if (!file.type.startsWith('image/')) {
                    showToast('Please select an image file.', 'error');
                    return;
                }
                
                // Show loading state
                const btn = document.querySelector('.profile-upload-btn');
                btn.innerHTML = "<i class='bx bx-loader-alt bx-spin'></i>";
                profileUploadForm.submit();
            }
        });
    }
});
