import { Routes } from '@angular/router';

import { Home } from './pages/home/home';
import { Login } from './pages/login/login';
import { Register } from './pages/register/register';
import { CandidateDashboard } from './pages/candidate-dashboard/candidate-dashboard';
import { RecruiterDashboard } from './pages/recruiter-dashboard/recruiter-dashboard';

import { roleGuard } from './guards/auth.guard';

export const routes: Routes = [
    { path: '', component: Home },

    { path: 'login', component: Login },

    { path: 'register', component: Register },

    {
        path: 'candidate-dashboard',
        component: CandidateDashboard,
        canActivate: [roleGuard('CANDIDATE')]
    },

    {
        path: 'recruiter-dashboard',
        component: RecruiterDashboard,
        canActivate: [roleGuard('RECRUITER')]
    },

    { path: '**', redirectTo: '' }
];