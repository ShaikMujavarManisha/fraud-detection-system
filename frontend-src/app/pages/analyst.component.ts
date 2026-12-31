import { Component } from '@angular/core';
import { MonitorComponent } from './monitor.component';

@Component({ selector: 'app-analyst', standalone: true, imports: [MonitorComponent], template: `<app-monitor></app-monitor>` })
export class AnalystComponent {}
