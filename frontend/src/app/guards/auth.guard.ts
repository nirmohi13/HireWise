import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from '../services/auth';

export const roleGuard = (requiredRole: string): CanActivateFn => {
    return () => {
        const authService = inject(AuthService);
        const router = inject(Router);

        if (!authService.isLoggedIn()) {
            return router.createUrlTree(['/login']);
        }

        const userRole = authService.getUserRole();

        if (userRole === requiredRole) {
            return true;
        }

        if (userRole === 'CANDIDATE') {
            return router.createUrlTree(['/candidate-dashboard']);
        }

        if (userRole === 'RECRUITER') {
            return router.createUrlTree(['/recruiter-dashboard']);
        }

        return router.createUrlTree(['/login']);
    };
};