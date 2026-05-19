import { useEffect, useState } from 'react'
import {
  BrowserRouter,
  Link,
  Navigate,
  NavLink,
  Route,
  Routes,
  useNavigate,
} from 'react-router-dom'
import api from './api'
import './App.css'

function AuthPage({ onLogin }) {
  const navigate = useNavigate()
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [name, setName] = useState('')
  const [registerMode, setRegisterMode] = useState(false)
  const [status, setStatus] = useState('')

  const toggleMode = () => {
    setRegisterMode(!registerMode)
    setStatus('')
  }

  const login = async (event) => {
    event.preventDefault()
    try {
      const response = await api.post('/auth/login', { email, password })
      onLogin(response.data)
      navigate('/dashboard')
    } catch (error) {
      setStatus(error.response?.data?.message || 'Login failed')
    }
  }

  const register = async (event) => {
    event.preventDefault()
    try {
      await api.post('/auth/register', {
        name,
        email,
        password,
      })
      setStatus('Registration complete. Please login to continue.')
      setRegisterMode(false)
      setName('')
      setPassword('')
    } catch (error) {
      setStatus(error.response?.data?.message || 'Register failed')
    }
  }

  return (
    <div className="panel">
      <h1>Simple Drive</h1>
      <p>Login or register to manage your files metadata.</p>
      <form onSubmit={registerMode ? register : login}>
        {registerMode && (
          <label>
            Name
            <input value={name} onChange={(e) => setName(e.target.value)} required />
          </label>
        )}
        <label>
          Email
          <input value={email} onChange={(e) => setEmail(e.target.value)} required />
        </label>
        <label>
          Password
          <input
            type="password"
            value={password}
            onChange={(e) => setPassword(e.target.value)}
            required
          />
        </label>
        <button type="submit">{registerMode ? 'Register' : 'Login'}</button>
      </form>
      <div className="action-row">
        <button type="button" className="link-button" onClick={toggleMode}>
          {registerMode ? 'Use existing account' : 'Create a new account'}
        </button>
      </div>
      {status && <div className="status">{status}</div>}
    </div>
  )
}

function Dashboard({ user }) {
  return (
    <div className="panel">
      <h1>Welcome, {user.name}</h1>
      <div className="summary-grid">
        <div className="card">
          <strong>User ID</strong>
          <span>{user.id}</span>
        </div>
        <div className="card">
          <strong>Email</strong>
          <span>{user.email}</span>
        </div>
        <div className="card">
          <strong>Storage used</strong>
          <span>{user.usedStorageBytes} bytes</span>
          <small>Your own file metadata usage. Shared files appear separately.</small>
        </div>
        <div className="card">
          <strong>Storage total</strong>
          <span>{user.totalStorageBytes} bytes</span>
        </div>
        <div className="card">
          <strong>Shared access</strong>
          <span>Files shared with you appear on the Shared Files page. Permission is VIEW for read-only or EDIT for metadata updates.</span>
        </div>
      </div>
      <div className="action-row">
        <Link to="/files" className="button">
          Manage files
        </Link>
        <Link to="/folders" className="button">
          Manage folders
        </Link>
        <Link to="/shared" className="button">
          Shared files
        </Link>
        <Link to="/reports" className="button">
          Reports
        </Link>
      </div>
    </div>
  )
}

function FilesPage({ user }) {
  const [files, setFiles] = useState([])
  const [filename, setFilename] = useState('')
  const [sizeBytes, setSizeBytes] = useState('')
  const [folderId, setFolderId] = useState('')
  const [shareFileId, setShareFileId] = useState('')
  const [shareUserId, setShareUserId] = useState('')
  const [shareType, setShareType] = useState('VIEW')
  const [versionFileId, setVersionFileId] = useState('')
  const [versionSize, setVersionSize] = useState('')
  const [versionNote, setVersionNote] = useState('')
  const [status, setStatus] = useState('')

  const loadFiles = async () => {
    try {
      const response = await api.get(`/users/${user.id}/files`)
      setFiles(response.data)
    } catch (error) {
      setStatus('Unable to load files')
    }
  }

  useEffect(() => { if (user) loadFiles() }, [user])

  const uploadFile = async (event) => {
    event.preventDefault()
    try {
      await api.post('/files', {
        filename,
        sizeBytes: Number(sizeBytes),
        ownerId: user.id,
        folderId: folderId ? Number(folderId) : null,
      })
      setFilename('')
      setSizeBytes('')
      setFolderId('')
      loadFiles()
      setStatus('File metadata uploaded')
    } catch (_) {
      setStatus('Upload failed')
    }
  }

  const shareFile = async (event) => {
    event.preventDefault()
    try {
      await api.post(`/files/${shareFileId}/share`, {
        targetUserId: Number(shareUserId),
        permissionType: shareType,
      })
      loadFiles()
      setStatus('File shared successfully')
    } catch (_) {
      setStatus('Share failed')
    }
  }

  const addVersion = async (event) => {
    event.preventDefault()
    try {
      await api.post(`/files/${versionFileId}/versions`, {
        userId: user.id,
        note: versionNote,
        sizeBytes: Number(versionSize),
      })
      setVersionNote('')
      setVersionSize('')
      setVersionFileId('')
      loadFiles()
      setStatus('Version added')
    } catch (_) {
      setStatus('Version upload failed')
    }
  }

  return (
    <div className="panel">
      <h1>Files</h1>
      <form className="stack" onSubmit={uploadFile}>
        <h2>Upload metadata</h2>
        <label>
          Filename
          <input value={filename} onChange={(e) => setFilename(e.target.value)} required />
        </label>
        <label>
          Size (bytes)
          <input
            type="number"
            value={sizeBytes}
            onChange={(e) => setSizeBytes(e.target.value)}
            required
          />
        </label>
        <label>
          Folder ID (optional)
          <input value={folderId} onChange={(e) => setFolderId(e.target.value)} />
        </label>
        <button type="submit">Upload metadata</button>
      </form>

      <div className="table-wrapper">
        <h2>Your files</h2>
        <table>
          <thead>
            <tr>
              <th>ID</th>
              <th>Name</th>
              <th>Size</th>
              <th>Version</th>
              <th>Shared</th>
            </tr>
          </thead>
          <tbody>
            {files.map((file) => (
              <tr key={file.fileId}>
                <td>{file.fileId}</td>
                <td>{file.filename}</td>
                <td>{file.sizeBytes}</td>
                <td>{file.currentVersion}</td>
                <td>{file.shared ? 'Yes' : 'No'}</td>
              </tr>
            ))}
            {files.length === 0 && (
              <tr>
                <td colSpan="5">No files uploaded yet.</td>
              </tr>
            )}
          </tbody>
        </table>
      </div>

      <form className="split-form" onSubmit={shareFile}>
        <div className="panel-card">
          <h2>Share file</h2>
          <label>
            File ID
            <input value={shareFileId} onChange={(e) => setShareFileId(e.target.value)} required />
          </label>
          <label>
            Target user ID
            <input value={shareUserId} onChange={(e) => setShareUserId(e.target.value)} required />
          </label>
          <label>
            Permission
            <select value={shareType} onChange={(e) => setShareType(e.target.value)}>
              <option value="VIEW">VIEW</option>
              <option value="EDIT">EDIT</option>
            </select>
          </label>
          <button type="submit">Share file</button>
        </div>

        <div className="panel-card">
          <h2>Add file version</h2>
          <label>
            File ID
            <input value={versionFileId} onChange={(e) => setVersionFileId(e.target.value)} required />
          </label>
          <label>
            New size (bytes)
            <input
              type="number"
              value={versionSize}
              onChange={(e) => setVersionSize(e.target.value)}
              required
            />
          </label>
          <label>
            Note
            <input value={versionNote} onChange={(e) => setVersionNote(e.target.value)} />
          </label>
          <button type="submit">Create version</button>
        </div>
      </form>
      {status && <div className="status">{status}</div>}
    </div>
  )
}

function SharedFilesPage({ user }) {
  const [sharedFiles, setSharedFiles] = useState([])
  const [status, setStatus] = useState('')

  const loadSharedFiles = async () => {
    try {
      const response = await api.get(`/users/${user.id}/shared-files`)
      setSharedFiles(response.data)
    } catch (_) {
      setStatus('Unable to load shared files')
    }
  }

  useEffect(() => {
    if (user) loadSharedFiles()
  }, [user])

  return (
    <div className="panel">
      <h1>Shared Files</h1>
      <p className="hint-text">
        Files shared with you by other users appear here. Access is based on the permission granted by the file owner (VIEW or EDIT).
      </p>
      <div className="table-wrapper">
        <table>
          <thead>
            <tr>
              <th>ID</th>
              <th>Name</th>
              <th>Owner ID</th>
              <th>Size</th>
              <th>Versions</th>
              <th>Shares</th>
            </tr>
          </thead>
          <tbody>
            {sharedFiles.map((file) => (
              <tr key={file.fileId}>
                <td>{file.fileId}</td>
                <td>{file.filename}</td>
                <td>{file.ownerId}</td>
                <td>{file.sizeBytes}</td>
                <td>{file.currentVersion}</td>
                <td>{file.sharedCount}</td>
              </tr>
            ))}
            {sharedFiles.length === 0 && (
              <tr>
                <td colSpan="6">No shared files available yet.</td>
              </tr>
            )}
          </tbody>
        </table>
      </div>
      {status && <div className="status">{status}</div>}
    </div>
  )
}

function FoldersPage({ user }) {
  const [foldername, setFoldername] = useState('')
  const [folders, setFolders] = useState([])
  const [status, setStatus] = useState('')

  const loadFolders = async () => {
    try {
      const response = await api.get(`/users/${user.id}/folders`)
      setFolders(response.data)
    } catch (_) {
      setStatus('Unable to load folders')
    }
  }

  useEffect(() => { if (user) loadFolders() }, [user])

  const createFolder = async (event) => {
    event.preventDefault()
    try {
      await api.post('/folders', { foldername, ownerId: user.id })
      setFoldername('')
      loadFolders()
      setStatus('Folder created')
    } catch (_) {
      setStatus('Create folder failed')
    }
  }

  return (
    <div className="panel">
      <h1>Folders</h1>
      <form className="stack" onSubmit={createFolder}>
        <label>
          Folder name
          <input value={foldername} onChange={(e) => setFoldername(e.target.value)} required />
        </label>
        <button type="submit">Create folder</button>
      </form>
      <div className="table-wrapper">
        <h2>Your folders</h2>
        <table>
          <thead>
            <tr>
              <th>ID</th>
              <th>Name</th>
              <th>Created</th>
            </tr>
          </thead>
          <tbody>
            {folders.map((folder) => (
              <tr key={folder.folderId}>
                <td>{folder.folderId}</td>
                <td>{folder.foldername}</td>
                <td>{new Date(folder.createdAt).toLocaleString()}</td>
              </tr>
            ))}
            {folders.length === 0 && (
              <tr>
                <td colSpan="3">No folders yet.</td>
              </tr>
            )}
          </tbody>
        </table>
      </div>
      {status && <div className="status">{status}</div>}
    </div>
  )
}

function ReportsPage() {
  const [topUser, setTopUser] = useState(null)
  const [topFile, setTopFile] = useState(null)
  const [status, setStatus] = useState('')

  useEffect(() => {
    const loadReports = async () => {
      try {
        const [userResponse, fileResponse] = await Promise.all([
          api.get('/reports/max-storage'),
          api.get('/reports/most-shared'),
        ])
        setTopUser(userResponse.data)
        setTopFile(fileResponse.data)
      } catch (_) {
        setStatus('Unable to load reports')
      }
    }
    loadReports()
  }, [])

  return (
    <div className="panel">
      <h1>Reports</h1>
      <div className="summary-grid">
        <div className="card">
          <strong>Max storage user</strong>
          {topUser ? (
            <>
              <span>{topUser.name}</span>
              <span>{topUser.usedStorageBytes} bytes used</span>
            </>
          ) : (
            <span>No data</span>
          )}
        </div>
        <div className="card">
          <strong>Most shared file</strong>
          {topFile ? (
            <>
              <span>{topFile.filename}</span>
              <span>{topFile.sharedCount} shares</span>
            </>
          ) : (
            <span>No data</span>
          )}
        </div>
      </div>
      {status && <div className="status">{status}</div>}
    </div>
  )
}

function App() {
  const [user, setUser] = useState(null)
  const [message, setMessage] = useState('')

  const logout = () => {
    setUser(null)
    setMessage('Logged out')
  }

  return (
    <BrowserRouter>
      <div className="app-shell">
        <header className="topbar">
          <div>
            <Link to="/" className="brand">
              Simple Drive
            </Link>
          </div>
          {user && (
            <nav className="nav-links">
              <NavLink to="/dashboard">Dashboard</NavLink>
              <NavLink to="/files">Files</NavLink>
              <NavLink to="/folders">Folders</NavLink>
              <NavLink to="/shared">Shared</NavLink>
              <NavLink to="/reports">Reports</NavLink>
              <button onClick={logout} className="button small">
                Sign out
              </button>
            </nav>
          )}
        </header>
        <main className="page-body">
          {message && <div className="status message">{message}</div>}
          <Routes>
            <Route
              path="/"
              element={user ? <Navigate to="/dashboard" /> : <AuthPage onLogin={(userData) => { setUser(userData); setMessage(''); }} />}
            />
            <Route
              path="/dashboard"
              element={user ? <Dashboard user={user} /> : <Navigate to="/" />}
            />
            <Route
              path="/files"
              element={user ? <FilesPage user={user} /> : <Navigate to="/" />}
            />
            <Route
              path="/folders"
              element={user ? <FoldersPage user={user} /> : <Navigate to="/" />}
            />
            <Route
              path="/shared"
              element={user ? <SharedFilesPage user={user} /> : <Navigate to="/" />}
            />
            <Route path="/reports" element={user ? <ReportsPage /> : <Navigate to="/" />} />
            <Route path="*" element={<Navigate to={user ? '/dashboard' : '/'} />} />
          </Routes>
        </main>
      </div>
    </BrowserRouter>
  )
}

export default App
