import './assets/main.css'

import { createApp } from 'vue'
import { createPinia } from 'pinia'

import App from './App.vue'
import router from './router'

fetch("/api/hello")
    .then(r => r.text())
    .then(text => {
        document.body.innerHTML = `<h1>${text}</h1>`;
    });
