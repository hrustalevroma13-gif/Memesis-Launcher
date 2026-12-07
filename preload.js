const { contextBridge, ipcRenderer } = require('electron');

contextBridge.exposeInMainWorld('memesisAPI', {
  loginMicrosoft: () => ipcRenderer.invoke('memesis:login-microsoft'),
  loginOffline: (username) => ipcRenderer.invoke('memesis:login-offline', username),
  launchGame: () => ipcRenderer.invoke('memesis:launch-game'),
  onStatus: (callback) => {
    if (typeof callback !== 'function') return () => {};
    const listener = (_event, data) => callback(data);
    ipcRenderer.on('memesis:status', listener);
    return () => ipcRenderer.removeListener('memesis:status', listener);
  }
});
