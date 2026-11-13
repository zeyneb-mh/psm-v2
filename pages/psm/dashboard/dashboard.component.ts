import { Component, OnInit } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { forkJoin } from 'rxjs';
import { environment } from '../../../../environments/environment';

interface Slice { label: string; value: number; pct: number; color: string; }

const COLORS = ['#405189', '#0ab39c', '#f7b84b', '#f06548', '#299cdb', '#878a99'];

@Component({
  selector: 'app-psm-dashboard',
  templateUrl: './dashboard.component.html'
})
export class DashboardComponent implements OnInit {
  breadCrumbItems = [{ label: 'PSM' }, { label: 'Tableau de bord', active: true }];
  loading = true;
  error = '';

  nbClients = 0;
  nbProjets = 0;
  budgetTotal = 0;
  dureeMoyenne = 0;
  withPdf = 0;
  withoutPdf = 0;
  pdfPct = 0;
  slices: Slice[] = [];
  pieBg = '#e9ecef';
  latest: any[] = [];

  private api = environment.apiUrl;

  constructor(private http: HttpClient) { }

  ngOnInit(): void {
    forkJoin({
      clients: this.http.get<any[]>(this.api + '/clients'),
      projets: this.http.get<any[]>(this.api + '/projets')
    }).subscribe({
      next: ({ clients, projets }) => {
        this.compute(clients, projets);
        this.loading = false;
      },
      error: () => { this.error = 'Impossible de charger les statistiques.'; this.loading = false; }
    });
  }

  private compute(clients: any[], projets: any[]): void {
    this.nbClients = clients.length;
    this.nbProjets = projets.length;
    this.budgetTotal = projets.reduce((s, p) => s + (p.budget || 0), 0);
    const durees = projets.filter(p => p.duree != null);
    this.dureeMoyenne = durees.length
      ? Math.round((durees.reduce((s, p) => s + p.duree, 0) / durees.length) * 10) / 10
      : 0;

    this.withPdf = projets.filter(p => p.hasPdf).length;
    this.withoutPdf = this.nbProjets - this.withPdf;
    this.pdfPct = this.nbProjets ? Math.round((this.withPdf / this.nbProjets) * 100) : 0;

    // budget par client
    const map = new Map<string, number>();
    projets.forEach(p => {
      const name = p.client?.nom ?? 'Sans client';
      map.set(name, (map.get(name) || 0) + (p.budget || 0));
    });
    let entries = Array.from(map.entries()).filter(e => e[1] > 0).sort((a, b) => b[1] - a[1]);
    if (entries.length > 5) {
      const rest = entries.slice(5).reduce((s, e) => s + e[1], 0);
      entries = [...entries.slice(0, 5), ['Autres', rest]];
    }
    const total = entries.reduce((s, e) => s + e[1], 0);
    this.slices = entries.map((e, i) => ({
      label: e[0], value: e[1], pct: total ? Math.round((e[1] / total) * 1000) / 10 : 0,
      color: COLORS[i % COLORS.length]
    }));

    if (total > 0) {
      let acc = 0;
      const parts = entries.map((e, i) => {
        const start = acc;
        acc += (e[1] / total) * 100;
        return COLORS[i % COLORS.length] + ' ' + start + '% ' + acc + '%';
      });
      this.pieBg = 'conic-gradient(' + parts.join(', ') + ')';
    } else {
      this.pieBg = '#e9ecef';
    }

    this.latest = [...projets].sort((a, b) => (b.id || 0) - (a.id || 0)).slice(0, 5);
  }
}
