import './App.css';
import {BrowserRouter as Router, Routes, Route, Navigate} from "react-router-dom";
import Navbar from "./components/Navbar";
import {lazy} from "react";
import {isAdmin, isAuthenticated} from "./auth.js";


const HomePage = lazy(() => import("./pages/HomePage"));
const EventDetailPage = lazy(() => import("./pages/EventDetailPage"));
const LoginPage = lazy(() => import("./pages/LoginPage"));
const UsersPage = lazy(() => import("./pages/UsersPage"));
const PopularPage = lazy(() => import("./pages/PopularPage"));
const EventsByCategoriesPage = lazy(() => import("./pages/EventsByCategoriesPage"));
const CategoriesPage = lazy(() => import("./pages/CategoriesPage"));
const EventsPage = lazy(() => import("./pages/EventsPage"));
const SearchResultPage = lazy(() => import("./pages/SearchResultPage"));
const EventsWithTagPage = lazy(() => import("./pages/EventsWithTagPage"));

const PrivateRoute = ({element}) => {
    return isAuthenticated() ? element : <Navigate to="/login"/>;
};

const AdminRoute = ({ element }) => {
    return isAdmin() ? element : <Navigate to="/login" />;
};

function App() {

    return (
        <>
            <div className="App">
                <Router>
                    <Navbar/>
                    {/*<div className="app-container">*/}
                    <div className="pt-5">
                        <Routes>
                            <Route path="/" element={<HomePage />} />
                            <Route path="/popular" element={<PopularPage />} />
                            <Route path="/events/categories" element={<EventsByCategoriesPage />} />
                            <Route path="/login" element={<LoginPage />} />
                            <Route path="/events/:id" element={<EventDetailPage />} />
                            <Route path="/search" element={<SearchResultPage />} />
                            <Route path="/events/tags/:tagName" element={<EventsWithTagPage/>} />

                            <Route path="/users" element={<AdminRoute element={<UsersPage />} />} />
                            <Route path="/categories" element={<PrivateRoute element={<CategoriesPage />} />} />
                            <Route path="/events" element={<PrivateRoute element={<EventsPage />} />} />
                        </Routes>
                    </div>
                </Router>
            </div>
        </>
    );
}

export default App;