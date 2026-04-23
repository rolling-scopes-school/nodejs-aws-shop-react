import { createTheme } from "@mui/material/styles";

export const theme = createTheme({
    palette: {
        primary: {
            main: '#53997d',        // ← navbar & buttons color
        },
        secondary: {
            main: '#995372',        // ← secondary buttons
        },
        background: {
            default: '#999753',     // ← page background
        }
    }
});