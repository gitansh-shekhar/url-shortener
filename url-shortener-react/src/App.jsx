import { BrowserRouter, Route } from "react-router-dom";
import LandingPage from "./components/LandingPage";
import { Routes } from "react-router-dom";
export default function App() {
  return (
      <>
        <BrowserRouter>
           <Routes>

            <Route path="/" element={<LandingPage />} />
           </Routes>
        </BrowserRouter>
      </>
  );
}