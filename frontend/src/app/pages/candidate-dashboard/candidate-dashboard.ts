
import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { HttpClient } from '@angular/common/http';

import { AuthService } from '../../services/auth';
import { Job, JobService } from '../../services/job';
import { Application, ApplicationService } from '../../services/application';

interface CandidateProfile {
  headline: string;
  phone: string;
  location: string;
  education: string;
  experienceYears: number;
  resumeUrl: string;
  summary: string;
}

interface Skill {
  id?: number;
  skillName: string;
  proficiencyLevel: string;
  yearsOfExperience: number;
}

@Component({
  selector: 'app-candidate-dashboard',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './candidate-dashboard.html',
  styleUrl: './candidate-dashboard.css'
})
export class CandidateDashboard implements OnInit {

  jobs: Job[] = [];
  applications: Application[] = [];
  skills: Skill[] = [];

  profile: CandidateProfile = {
    headline: '',
    phone: '',
    location: '',
    education: '',
    experienceYears: 0,
    resumeUrl: '',
    summary: ''
  };

  profileEditing = false;

  newSkill: Skill = {
    skillName: '',
    proficiencyLevel: 'Beginner',
    yearsOfExperience: 0
  };

  activeTab = 'jobs';
  loading = false;
  message = '';
  errorMessage = '';

  private apiUrl = 'http://localhost:8080/api/candidates';

  constructor(
    private jobService: JobService,
    private applicationService: ApplicationService,
    private http: HttpClient,
    private authService: AuthService,
    private router: Router,
    private cdr: ChangeDetectorRef
  ) { }

  ngOnInit(): void {
    this.loadJobs();
    this.loadApplications();
    this.loadProfile();
    this.loadSkills();
  }

  private showSuccess(message: string): void {
    this.message = message;
    this.errorMessage = '';
    this.cdr.detectChanges();
  }

  private showError(message: string): void {
    this.errorMessage = message;
    this.message = '';
    this.cdr.detectChanges();
  }

  loadJobs(): void {
    this.jobService.getJobs().subscribe({
      next: data => {
        this.jobs = data;
        this.cdr.detectChanges();
      },
      error: () => this.showError('Unable to load jobs.')
    });
  }

  loadApplications(): void {
    this.applicationService.getMyApplications().subscribe({
      next: data => {
        this.applications = data;
        this.cdr.detectChanges();
      },
      error: () => this.showError('Unable to load applications.')
    });
  }

  loadProfile(): void {
    this.http.get<CandidateProfile>(`${this.apiUrl}/profile`)
      .subscribe({
        next: data => {
          this.profile = { ...data };
          this.cdr.detectChanges();
        },
        error: () => this.showError('Unable to load profile.')
      });
  }

  startProfileEdit(): void {
    this.message = '';
    this.errorMessage = '';
    this.profileEditing = true;
  }

  cancelProfileEdit(): void {
    this.profileEditing = false;
    this.loadProfile();
  }

  updateProfile(): void {
    this.http.put<CandidateProfile>(
      `${this.apiUrl}/profile`,
      this.profile
    ).subscribe({
      next: data => {
        this.profile = { ...data };
        this.profileEditing = false;
        this.showSuccess('Profile updated successfully!');
      },
      error: error => {
        this.showError(
          error.error?.message || 'Unable to update profile.'
        );
      }
    });
  }

  loadSkills(): void {
    this.http.get<Skill[]>(`${this.apiUrl}/skills`)
      .subscribe({
        next: data => {
          this.skills = data;
          this.cdr.detectChanges();
        },
        error: error => {
          this.showError(
            error.error?.message || 'Unable to load skills.'
          );
        }
      });
  }

  addSkill(): void {
    if (!this.newSkill.skillName.trim()) {
      this.showError('Please enter a skill name.');
      return;
    }

    this.http.post<Skill>(
      `${this.apiUrl}/skills`,
      this.newSkill
    ).subscribe({
      next: () => {
        this.newSkill = {
          skillName: '',
          proficiencyLevel: 'Beginner',
          yearsOfExperience: 0
        };

        this.showSuccess('Skill added successfully!');
        this.loadSkills();
      },
      error: error => {
        this.showError(
          error.error?.message || 'Unable to add skill.'
        );
      }
    });
  }


  deleteSkill(skillId: number | undefined): void {
    if (skillId === undefined) {
      this.showError('Skill ID is missing.');
      return;
    }

    this.http.delete(`${this.apiUrl}/skills/${skillId}`, {
      responseType: 'text'
    }).subscribe({
      next: () => {
        // Remove the deleted skill immediately from the displayed list.
        this.skills = this.skills.filter(
          skill => skill.id !== skillId
        );

        this.showSuccess('Skill deleted successfully!');
      },
      error: error => {
        console.error('Delete skill error:', error);
        this.showError(
          error.error?.message || 'Unable to delete skill.'
        );
      }
    });
  }


  applyForJob(jobId: number): void {
    this.applicationService.applyForJob(jobId).subscribe({
      next: () => {
        this.showSuccess('Application submitted successfully!');
        this.loadApplications();
      },
      error: error => {
        this.showError(
          error.error?.message ||
          'Unable to apply. You may have already applied.'
        );
      }
    });
  }

  hasApplied(jobId: number): boolean {
    return this.applications.some(app => app.jobId === jobId);
  }

  logout(): void {
    this.authService.logout();
    this.router.navigate(['/login']);
  }
}
