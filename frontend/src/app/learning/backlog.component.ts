import { Component, signal } from "@angular/core";
import { stories, Story } from "./stories";

@Component({
  templateUrl: "./backlog.component.html",
})
export class BacklogComponent {
  readonly stories = stories;
  readonly selected = signal<Story | null>(null);
}
