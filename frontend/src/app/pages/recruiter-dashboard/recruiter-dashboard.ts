
import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';

import { AuthService } from '../../services/auth';

interface Job {
  id: number;
  title: string;
  description: string;
  requirements: string;
  location: string;
  employmentType: string;
  salaryMin: number;
  salaryMax: number;
  experienceRequired: number;
  openings: number;
  active: boolean;
}

interface Application {
  id: number;
  jobId: number;
  jobTitle: string;
  candidateName: string;
  status: string;
  appliedAt: string;
}

interface Match {
  candidateId: number;
  candidateName: string;
  candidateEmail: string;
  jobId: number;
  jobTitle: string;
  matchPercentage: number;
}

@Component({
  selector: 'app-recruiter-dashboard',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './recruiter-dashboard.html',
  styleUrl: './recruiter-dashboard.css'
})
export class RecruiterDashboard implements OnInit {

  private jobsUrl = 'http://localhost:8080/api/jobs';
  private myJobsUrl = 'http://localhost:8080/api/jobs/my';
  private applicationsUrl = 'http://localhost:8080/api/applications';
  private matchingUrl = 'http://localhost:8080/api/matching';

  jobs: Job[] = [];
  applications: Application[] = [];
  matches: Match[] = [];

  activeTab = 'overview';
  selectedJobId: number | null = null;

  showJobForm = false;
  loading = false;
  message = '';
  errorMessage = '';

  newJob = {
    title: '',
    description: '',
    requirements: '',
    location: '',
    employmentType: 'Full-Time',
    salaryMin: 0,
    salaryMax: 0,
    experienceRequired: 0,
    openings: 1
  };

  constructor(
    private http: HttpClient,
    private authService: AuthService,
    private router: Router,
    private cdr: ChangeDetectorRef
  ) { }

  ngOnInit(): void {
    this.loadJobs();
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
    this.http.get<Job[]>(this.myJobsUrl).subscribe({
      next: data => {
        this.jobs = data;
        this.cdr.detectChanges();
      },
      error: error => {
        console.error('Load recruiter jobs error:', error);
        this.showError('Unable to load your job listings.');
      }
    });
  }

  createJob(): void {
    if (
      !this.newJob.title.trim() ||
      !this.newJob.description.trim() ||
      !this.newJob.requirements.trim() ||
      !this.newJob.location.trim()
    ) {
      this.showError('Please complete all required job details.');
      return;
    }

    if (this.newJob.salaryMax < this.newJob.salaryMin) {
      this.showError('Maximum salary must be greater than or equal to minimum salary.');
      return;
    }

    this.loading = true;

    this.http.post<Job>(this.jobsUrl, this.newJob).subscribe({
      next: () => {
        this.loading = false;
        this.showJobForm = false;

        this.newJob = {
          title: '',
          description: '',
          requirements: '',
          location: '',
          employmentType: 'Full-Time',
          salaryMin: 0,
          salaryMax: 0,
          experienceRequired: 0,
          openings: 1
        };

        this.showSuccess('Job posted successfully!');
        this.loadJobs();
      },
      error: error => {
        this.loading = false;
        console.error('Create job error:', error);
        this.showError(
          error.error?.message || 'Unable to create job posting.'
        );
      }
    });
  }

  viewApplications(job: Job): void {
    this.selectedJobId = job.id;
    this.activeTab = 'applications';
    this.message = '';
    this.errorMessage = '';

    this.http.get<Application[]>(
      `${this.applicationsUrl}/job/${job.id}`
    ).subscribe({
      next: data => {
        this.applications = data;
        this.cdr.detectChanges();
      },
      error: error => {
        console.error('Load applications error:', error);
        this.showError('Unable to load applications for this job.');
      }
    });
  }

  updateApplicationStatus(
    application: Application,
    newStatus: string
  ): void {
    const previousStatus = application.status;

    this.http.patch(
      `${this.applicationsUrl}/${application.id}/status`,
      {},
      { params: { status: newStatus }, responseType: 'text' }
    ).subscribe({
      next: () => {
        application.status = newStatus;
        this.showSuccess('Application status updated successfully!');
      },
      error: error => {
        application.status = previousStatus;
        console.error('Update status error:', error);
        this.showError(
          error.error?.message || 'Unable to update application status.'
        );
      }
    });
  }

  viewMatches(job: Job): void {
    this.selectedJobId = job.id;
    this.activeTab = 'matching';
    this.message = '';
    this.errorMessage = '';

    this.http.get<Match[]>(
      `${this.matchingUrl}/job/${job.id}`
    ).subscribe({
      next: data => {
        this.matches = data;
        this.cdr.detectChanges();
      },
      error: error => {
        console.error('Load matching candidates error:', error);
        this.showError('Unable to load AI matching results.');
      }
    });
  }

  get totalApplications(): number {
    return this.jobs.reduce((total, job) => {
      return total + (this.applications.filter(
        app => app.jobId === job.id
      ).length);
    }, 0);
  }

  get activeJobsCount(): number {
    return this.jobs.filter(job => job.active).length;
  }
  logout(): void {
    this.authService.logout();
    this.router.navigate(['/login']);
  }
}
