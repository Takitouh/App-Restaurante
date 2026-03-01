import {StrictMode} from 'react'
import {createRoot} from 'react-dom/client'
import RouterImpl from './router/RouterImpl.jsx'

createRoot(document.getElementById('root')).render(
    <StrictMode>
        <RouterImpl>

        </RouterImpl>
    </StrictMode>,
)
