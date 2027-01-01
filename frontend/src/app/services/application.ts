import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface Application {
  id: number;
  jobId: number;
  jobTitle: string;
  candidateName: string;
  status: string;
  appliedAt: string;
}

@Injectable({
  providedIn: 'root'
})
export class ApplicationService {
  private apiUrl = 'http://localhost:8080/api/applications';

  constructor(private http: HttpClient) { }

  applyForJob(jobId: number): Observable<Application> {
    return this.http.post<Application>(
      `${this.apiUrl}/${jobId}/apply`, {}
    );
  }

  getMyApplications(): Observable<Application[]> {
    return this.http.get<Application[]>(`${this.apiUrl}/my`);
  }
}