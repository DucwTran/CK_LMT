<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Upload PDF - PDF Converter</title>
    <style>
        * {
            margin: 0;
            padding: 0;
            box-sizing: border-box;
            font-family: "Inter", sans-serif;
        }

        body {
            background: linear-gradient(135deg, #f5f7fa, #e6efff);
            display: flex;
            justify-content: center;
            align-items: center;
            min-height: 100vh;
            padding: 2rem 1rem;
        }

        .wrapper {
            width: 100%;
            max-width: 580px;
        }

        /* Logo */
        .logo {
            font-size: 2rem;
            font-weight: 800;
            margin-bottom: 1.5rem;
            color: #2d3648;
            text-align: center;
        }

        /* Back link */
        .back-link {
            display: inline-flex;
            align-items: center;
            gap: 0.4rem;
            color: #2563eb;
            text-decoration: none;
            font-weight: 600;
            font-size: 0.9rem;
            margin-bottom: 1rem;
            transition: 0.2s;
        }

        .back-link:hover {
            color: #1d4ed8;
        }

        /* Card */
        .card {
            background: #ffffff;
            padding: 2.5rem 2rem;
            border-radius: 1.2rem;
            box-shadow: 0 15px 35px rgba(0,0,0,0.08);
            border: 1px solid #e5e7eb;
        }

        h2 {
            font-size: 1.75rem;
            font-weight: 700;
            margin-bottom: 1.5rem;
            color: #2d3648;
            text-align: center;
        }

        /* Alert */
        .alert {
            margin-bottom: 1.5rem;
            padding: 0.9rem 1rem;
            border-radius: 0.6rem;
            font-size: 0.9rem;
            background: #fee2e2;
            color: #b91c1c;
            border: 1px solid #fecaca;
        }

        /* Upload area */
        .upload-area {
            border: 2px dashed #cbd5e1;
            border-radius: 0.8rem;
            padding: 3rem 2rem;
            text-align: center;
            background: #f9fafb;
            transition: 0.2s;
            cursor: pointer;
            margin-bottom: 1.5rem;
        }

        .upload-area:hover {
            border-color: #2563eb;
            background: #eff6ff;
        }

        .upload-area.dragover {
            border-color: #2563eb;
            background: #dbeafe;
        }

        .upload-icon {
            font-size: 3rem;
            margin-bottom: 1rem;
            opacity: 0.4;
        }

        .upload-text {
            color: #4b5563;
            font-size: 1rem;
            margin-bottom: 0.5rem;
        }

        .upload-text strong {
            color: #2563eb;
            font-weight: 600;
        }

        .upload-subtext {
            color: #64748b;
            font-size: 0.85rem;
        }

        /* File input hidden */
        input[type="file"] {
            display: none;
        }

        /* Selected file display */
        .selected-file {
            display: none;
            align-items: center;
            gap: 0.8rem;
            padding: 1rem;
            background: #f0f9ff;
            border: 1px solid #bfdbfe;
            border-radius: 0.6rem;
            margin-bottom: 1.5rem;
        }

        .selected-file.show {
            display: flex;
        }

        .file-icon {
            font-size: 1.5rem;
        }

        .file-info {
            flex: 1;
        }

        .file-name {
            font-weight: 600;
            color: #2d3648;
            font-size: 0.95rem;
            margin-bottom: 0.2rem;
        }

        .file-size {
            color: #64748b;
            font-size: 0.8rem;
        }

        .remove-file {
            background: none;
            border: none;
            color: #ef4444;
            cursor: pointer;
            font-size: 1.2rem;
            padding: 0.3rem;
            line-height: 1;
            transition: 0.2s;
        }

        .remove-file:hover {
            color: #dc2626;
        }

        /* Button */
        button[type="submit"] {
            width: 100%;
            background: #2563eb;
            border: none;
            padding: 0.9rem;
            color: white;
            font-size: 1.05rem;
            border-radius: 0.6rem;
            cursor: pointer;
            font-weight: 600;
            transition: 0.25s;
        }

        button[type="submit"]:hover:not(:disabled) {
            background: #1d4ed8;
        }

        button[type="submit"]:disabled {
            background: #94a3b8;
            cursor: not-allowed;
        }

        /* Responsive */
        @media (max-width: 640px) {
            .card {
                padding: 2rem 1.5rem;
            }

            .upload-area {
                padding: 2rem 1rem;
            }

            h2 {
                font-size: 1.5rem;
            }
        }
    </style>
</head>
<body>
    <div class="wrapper">
        <div class="logo">PDF Converter</div>

        <a href="dashboard" class="back-link">← Back to Dashboard</a>

        <div class="card">
            <h2>Upload PDF for Conversion</h2>

            <% if (request.getAttribute("error") != null) { %>
                <div class="alert">
                    ⚠ <%= request.getAttribute("error") %>
                </div>
            <% } %>

            <form action="upload" method="post" enctype="multipart/form-data" id="uploadForm">
                <div class="upload-area" id="uploadArea">
                    <div class="upload-icon">📄</div>
                    <div class="upload-text">
                        <strong>Click to upload</strong> or drag and drop
                    </div>
                    <div class="upload-subtext">PDF files only (Max 10MB)</div>
                </div>

                <input type="file" name="file" accept=".pdf" required id="fileInput">

                <div class="selected-file" id="selectedFile">
                    <span class="file-icon">📎</span>
                    <div class="file-info">
                        <div class="file-name" id="fileName"></div>
                        <div class="file-size" id="fileSize"></div>
                    </div>
                    <button type="button" class="remove-file" id="removeFile">×</button>
                </div>

                <button type="submit" id="submitBtn" disabled>Upload & Convert</button>
            </form>
        </div>
    </div>

    <script>
        const uploadArea = document.getElementById('uploadArea');
        const fileInput = document.getElementById('fileInput');
        const selectedFile = document.getElementById('selectedFile');
        const fileName = document.getElementById('fileName');
        const fileSize = document.getElementById('fileSize');
        const removeFile = document.getElementById('removeFile');
        const submitBtn = document.getElementById('submitBtn');

        // Click to upload
        uploadArea.addEventListener('click', () => {
            fileInput.click();
        });

        // File selected
        fileInput.addEventListener('change', (e) => {
            handleFile(e.target.files[0]);
        });

        // Drag and drop
        uploadArea.addEventListener('dragover', (e) => {
            e.preventDefault();
            uploadArea.classList.add('dragover');
        });

        uploadArea.addEventListener('dragleave', () => {
            uploadArea.classList.remove('dragover');
        });

        uploadArea.addEventListener('drop', (e) => {
            e.preventDefault();
            uploadArea.classList.remove('dragover');
            
            const files = e.dataTransfer.files;
            if (files.length > 0) {
                fileInput.files = files;
                handleFile(files[0]);
            }
        });

        // Remove file
        removeFile.addEventListener('click', () => {
            fileInput.value = '';
            selectedFile.classList.remove('show');
            submitBtn.disabled = true;
        });

        // Handle file
        function handleFile(file) {
            if (file) {
                fileName.textContent = file.name;
                fileSize.textContent = formatFileSize(file.size);
                selectedFile.classList.add('show');
                submitBtn.disabled = false;
            }
        }

        // Format file size
        function formatFileSize(bytes) {
            if (bytes === 0) return '0 Bytes';
            const k = 1024;
            const sizes = ['Bytes', 'KB', 'MB', 'GB'];
            const i = Math.floor(Math.log(bytes) / Math.log(k));
            return Math.round(bytes / Math.pow(k, i) * 100) / 100 + ' ' + sizes[i];
        }
    </script>
</body>
</html>