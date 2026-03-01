import {useEffect} from "react";

export const useHideScrollBar = () => {
    useEffect(() => {
        document.body.style.overflowY = "hidden"
        return () => {
            document.body.style.overflowY = "visible"
        }
    }, [])
}